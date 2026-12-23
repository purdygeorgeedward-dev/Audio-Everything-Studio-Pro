#pragma once
#include <cmath>
#include <cstdint>
#include <algorithm>

/** Single audio-thread metronome. Beat position is sample-clocked, not a UI timer. */
class PulseClock {
    double beatPhase_=0.0, tonePhase_=0.0, samplesPerBeat_=24000.0;
    int32_t rate_=48000;
    int32_t pulseFrames_=0;
    static constexpr double pi=3.14159265358979323846;
public:
    void reset(int32_t rate, int bpm) noexcept {
        rate_=std::max(8000,rate);
        samplesPerBeat_=60.0*rate_/std::clamp(bpm,20,300);
        beatPhase_=0.0;tonePhase_=0.0;pulseFrames_=0;
    }
    void render(float* out,int32_t frames,int32_t channels) noexcept {
        const int32_t length=std::max(1,rate_/30); // ~33 ms, quiet tapered tone
        for(int32_t i=0;i<frames;i++){
            if(beatPhase_>=samplesPerBeat_){beatPhase_-=samplesPerBeat_;pulseFrames_=0;tonePhase_=0.0;}
            float value=0.0f;
            if(pulseFrames_<length){
                const double envelope=std::sin(pi*static_cast<double>(pulseFrames_)/length);
                value=static_cast<float>(0.12*envelope*std::sin(tonePhase_));
                tonePhase_+=2.0*pi*880.0/rate_;
                ++pulseFrames_;
            }
            for(int32_t c=0;c<channels;c++)out[i*channels+c]=value;
            beatPhase_+=1.0;
        }
    }
};
