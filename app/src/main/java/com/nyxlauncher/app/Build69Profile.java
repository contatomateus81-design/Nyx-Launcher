package com.nyxlauncher.app;

/** Only call nativeConfigure from an in-process game host after it has loaded libsamp. */
final class Build69Profile {
    final String host, nick;
    final int port;
    private Build69Profile(String host,int port,String nick) {
        this.host=host; this.port=port; this.nick=nick;
    }
    static Build69Profile parse(String address,String name) {
        SampQuery.Endpoint endpoint=SampQuery.Endpoint.parse(address);
        String host=endpoint.host(), nick=name.trim();
        if (host.length()>126)
            throw new IllegalArgumentException("Use um IPv4 ou nome de domínio com até 126 caracteres.");
        if (!nick.matches("[A-Za-z0-9_\\[\\]]{3,24}"))
            throw new IllegalArgumentException("Nickname: 3 a 24 letras ASCII, números, _, [ ou ].");
        return new Build69Profile(host,endpoint.port(),nick);
    }
    boolean configureLoadedClient() { return nativeConfigure(host,port,nick); }
    private static native boolean nativeConfigure(String host,int port,String nick);
}
