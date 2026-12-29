package com.nyxlauncher.app;
import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.charset.Charset;
import java.util.*;
import java.util.concurrent.*;
public class SampQueryChecks {
    static int checks;
    static void check(boolean ok){ if(!ok)throw new AssertionError("check "+(checks+1)); checks++; }
    static void invalid(String s){try{SampQuery.Endpoint.parse(s);throw new AssertionError(s);}catch(IllegalArgumentException expected){checks++;}}
    static byte[] response(byte[] header){
        ByteBuffer b=ByteBuffer.allocate(512).order(ByteOrder.LITTLE_ENDIAN);
        b.put(header).put((byte)1).putShort((short)25).putShort((short)300);
        for(String s:List.of("São Paulo", "RP", "Português")){
            byte[] raw=s.getBytes(Charset.forName("windows-1252")); b.putInt(raw.length).put(raw);
        }
        return Arrays.copyOf(b.array(),b.position());
    }
    public static void main(String[] x)throws Exception{
        check(SampQuery.Endpoint.parse(" local.test ").port()==7777);
        check(SampQuery.Endpoint.parse("127.0.0.1:4567").port()==4567);
        for(String s:List.of("", "a..b", "a:65536", "a:0", "a:-22", "[::1]", "samp://abc", "-z", "foo_bar"))invalid(s);
        Inet4Address ip=(Inet4Address)InetAddress.getByName("127.0.0.1");
        byte[] head=SampQuery.header(ip,7777);
        check(Arrays.equals(head,new byte[]{83,65,77,80,127,0,0,1,97,30,105}));
        byte[] valid=response(head);
        check(SampQuery.decode(head,valid,valid.length).name().equals("São Paulo"));
        for(int n=0;n<valid.length;n++){
            try{SampQuery.decode(head,valid,n);throw new AssertionError("truncation: "+n);}catch(IOException expected){checks++;}
        }
        byte[] garbage=valid.clone(); garbage[16]=(byte)0xff; garbage[19]=(byte)0x80;
        try{SampQuery.decode(head,garbage,garbage.length);throw new AssertionError();}catch(IOException expected){checks++;}
        ExecutorService executor=Executors.newSingleThreadExecutor();
        try(DatagramSocket fake=new DatagramSocket(0,ip)){
            int port=fake.getLocalPort(); fake.setSoTimeout(1500);
            Future<Boolean> mock=executor.submit(()->{
                DatagramPacket p=new DatagramPacket(new byte[32],32); fake.receive(p);
                byte[] req=Arrays.copyOf(p.getData(),p.getLength()), reply=response(req);
                fake.send(new DatagramPacket(reply,reply.length,p.getSocketAddress()));
                return Arrays.equals(req,SampQuery.header(ip,port));
            });
            SampQuery.Info info=SampQuery.query(new SampQuery.Endpoint("127.0.0.1",port),1500);
            check(mock.get(2,TimeUnit.SECONDS)); check(info.players()==25&&info.capacity()==300&&info.password()&&info.mode().equals("RP"));
            try{SampQuery.query(new SampQuery.Endpoint("127.0.0.1",port),120);throw new AssertionError();}catch(SocketTimeoutException expected){checks++;}
        }finally{executor.shutdownNow();}
        System.out.println(checks+" verificações Java/UDP locais passaram");
    }
}
