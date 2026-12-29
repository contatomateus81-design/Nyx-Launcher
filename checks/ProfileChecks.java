package com.nyxlauncher.app;
public class ProfileChecks {
    public static void main(String[] args) {
        Build69Profile p=Build69Profile.parse(" rp.exemplo.net:12345 "," [NYX]_Player ");
        if(!p.host.equals("rp.exemplo.net") || p.port!=12345 || !p.nick.equals("[NYX]_Player")) throw new AssertionError();
        if(Build69Profile.parse("127.0.0.1","Nyx").port!=7777) throw new AssertionError();
        String[][] bad={{"localhost:0","Nyx"},{"ab..cd","Nyx"},{"127.0.0.1","aa"},{"localhost","a b"},
            {"localhost","João"},{"localhost","a".repeat(25)},{"a".repeat(63)+"."+"b".repeat(63),"Nyx"}};
        for(String[] pair:bad){
            try { Build69Profile.parse(pair[0],pair[1]); throw new AssertionError(pair[0]+" "+pair[1]); }
            catch(IllegalArgumentException expected) {}
        }
        System.out.println((2+bad.length)+" verificações do perfil Java passaram");
    }
}
