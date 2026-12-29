#include "nyx_profile.h"
#include <cassert>
#include <iostream>
int main(){
    assert(nyx::validProfile("rp.exemplo.net",12345,"[NYX]_Player"));
    assert(nyx::validProfile("127.0.0.1",7777,"Nyx"));
    assert(!nyx::validProfile("localhost",0,"Nyx"));
    assert(!nyx::validProfile("ab..cd",7777,"Nyx"));
    assert(!nyx::validProfile("127.0.0.1",7777,"aa"));
    assert(!nyx::validProfile("localhost",7777,"a b"));
    assert(!nyx::validProfile("localhost",7777,"Jo\xC3\xA3o"));
    assert(!nyx::validProfile("localhost",7777,std::string(25,'a')));
    assert(!nyx::validProfile(std::string(63,'a')+"."+std::string(63,'b'),7777,"Nyx"));
    std::cout << "9 verificações do perfil C++ passaram\n";
}
