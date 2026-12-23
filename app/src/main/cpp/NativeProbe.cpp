#include <jni.h>
#include <oboe/Oboe.h>
#include <atomic>
#include <memory>
#include <string>
#include "PulseClock.h"

namespace {
class Probe final : public oboe::AudioStreamDataCallback {
public:
    PulseClock clock;
    std::atomic<uint32_t> callbacks{0},frames{0};
    oboe::DataCallbackResult onAudioReady(oboe::AudioStream* stream, void* audio, int32_t numFrames) override {
        clock.render(static_cast<float*>(audio),numFrames,stream->getChannelCount());
        callbacks.fetch_add(1,std::memory_order_relaxed);
        frames.fetch_add(static_cast<uint32_t>(numFrames),std::memory_order_relaxed);
        return oboe::DataCallbackResult::Continue;
    }
};
Probe probe;
std::shared_ptr<oboe::AudioStream> stream;
void stop() {
    if (stream) { stream->requestStop(); stream->close(); stream.reset(); }
}
jstring string(JNIEnv* env,const std::string& s){return env->NewStringUTF(s.c_str());}
}
extern "C" JNIEXPORT jstring JNICALL Java_com_purdy_studio_AudioProbe_start(JNIEnv* env,jclass,jint bpm) {
    stop();
    oboe::AudioStreamBuilder builder;
    builder.setDirection(oboe::Direction::Output);
    builder.setPerformanceMode(oboe::PerformanceMode::LowLatency);
    builder.setSharingMode(oboe::SharingMode::Shared);
    builder.setFormat(oboe::AudioFormat::Float);
    builder.setChannelCount(2);
    builder.setUsage(oboe::Usage::Media);
    builder.setDataCallback(&probe);
    auto r=builder.openStream(stream);
    if(r!=oboe::Result::OK){stop();return string(env,std::string("Error opening: ")+oboe::convertToText(r));}
    if(stream->getFormat()!=oboe::AudioFormat::Float){stop();return string(env,"Error: negotiated format is not float.");}
    probe.clock.reset(stream->getSampleRate(),bpm);probe.callbacks.store(0);probe.frames.store(0);
    r=stream->requestStart();
    if(r!=oboe::Result::OK){stop();return string(env,std::string("Error starting: ")+oboe::convertToText(r));}
    return string(env,"Started");
}
extern "C" JNIEXPORT void JNICALL Java_com_purdy_studio_AudioProbe_stop(JNIEnv*,jclass){stop();}
extern "C" JNIEXPORT jstring JNICALL Java_com_purdy_studio_AudioProbe_metrics(JNIEnv* env,jclass){
    if(!stream) return string(env,"Stopped");
    auto perf=stream->getPerformanceMode()==oboe::PerformanceMode::LowLatency ? "Low latency" : "Other";
    std::string text="Sample rate: "+std::to_string(stream->getSampleRate())+" Hz\nFrames per burst: "+std::to_string(stream->getFramesPerBurst())+
        "\nBuffer frames: "+std::to_string(stream->getBufferSizeInFrames())+"\nPerformance mode: "+perf+
        "\nCallbacks: "+std::to_string(probe.callbacks.load())+"\nFrames rendered: "+std::to_string(probe.frames.load())+
        "\nStream state: "+oboe::convertToText(stream->getState());
    return string(env,text);
}
