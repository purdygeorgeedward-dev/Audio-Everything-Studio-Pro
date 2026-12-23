#include "../app/src/main/cpp/PulseClock.h"
#include <cassert>
#include <vector>
#include <cmath>
#include <iostream>

int main(){
    PulseClock clock; clock.reset(48000,120);
    std::vector<float> sound(96000*2);
    // Exercise irregular blocks, as the actual callback may request variable sizes.
    int offset=0;
    while(offset<96000){int n=std::min(193,96000-offset);clock.render(sound.data()+offset*2,n,2);offset+=n;}
    for(int i=0;i<96000;i++){
        auto v=sound[2*i]; assert(std::abs(v)<=0.12001f);assert(v==sound[2*i+1]);
        if (i%24000>=1600) assert(v==0.0f);
    }
    for(int beat=0;beat<4;beat++){
        float peak=0;for(int j=0;j<1600;j++)peak=std::max(peak,std::abs(sound[2*(beat*24000+j)]));
        assert(peak>0.1f);
    }
    std::cout<<"PASS: sample-clocked 120 BPM, stereo, level bounds, four beat onsets across callback boundaries\n";
}
