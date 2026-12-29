#pragma once
#include <string>
namespace nyx {
inline bool validHost(const std::string& host) {
    if (host.empty() || host.size()>126) return false;
    unsigned label=0;
    char previous='.';
    for (char c : host) {
        const bool alnum=(c>='a'&&c<='z')||(c>='A'&&c<='Z')||(c>='0'&&c<='9');
        if (c=='.') {
            if (label==0 || previous=='-') return false;
            label=0;
        } else {
            if ((!alnum && c!='-') || (label==0 && !alnum) || ++label>63) return false;
        }
        previous=c;
    }
    if (label==0 || previous=='-') return false;
    return true;
}
inline bool validProfile(const std::string& host,int port,const std::string& nick) {
    if (!validHost(host) || port<1 || port>65535 || nick.size()<3 || nick.size()>24) return false;
    for (char c : nick) if (!((c>='a'&&c<='z')||(c>='A'&&c<='Z')||(c>='0'&&c<='9')||c=='_'||c=='['||c==']')) return false;
    return true;
}
}
