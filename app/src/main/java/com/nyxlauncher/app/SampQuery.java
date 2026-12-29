package com.nyxlauncher.app;

import java.io.*;
import java.net.*;
import java.nio.*;
import java.nio.charset.Charset;
import java.util.Arrays;

/** Standard SA-MP information query. Does not start a game session. */
public final class SampQuery {
    private static final Charset TEXT = Charset.forName("windows-1252");
    private static final int HEADER_LENGTH = 11;
    public record Endpoint(String host, int port) {
        public static Endpoint parse(String value) {
            value = value.trim();
            int colon = value.indexOf(':');
            String host = colon < 0 ? value : value.substring(0, colon);
            String port = colon < 0 ? "7777" : value.substring(colon + 1);
            if (host.length() > 253 || !host.matches("[A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?(?:[.][A-Za-z0-9](?:[A-Za-z0-9-]{0,61}[A-Za-z0-9])?)*") || !port.matches("[0-9]{1,5}"))
                throw new IllegalArgumentException("Informe um domínio ou IPv4, com porta opcional.");
            int n = Integer.parseInt(port);
            if (n < 1 || n > 65535) throw new IllegalArgumentException("A porta deve estar entre 1 e 65535.");
            return new Endpoint(host, n);
        }
    }
    public record Info(boolean password, int players, int capacity, String name, String mode, String language) {}
    static byte[] header(Inet4Address ip, int port) {
        byte[] addr = ip.getAddress();
        return new byte[]{'S','A','M','P',addr[0],addr[1],addr[2],addr[3],(byte)port,(byte)(port >>> 8),'i'};
    }
    public static Info query(Endpoint endpoint, int timeoutMs) throws IOException {
        Inet4Address ip = null;
        for (InetAddress addr : InetAddress.getAllByName(endpoint.host())) {
            if (addr instanceof Inet4Address) { ip = (Inet4Address)addr; break; }
        }
        if (ip == null) throw new UnknownHostException("O endereço não tem IPv4.");
        byte[] req = header(ip, endpoint.port());
        try (DatagramSocket s = new DatagramSocket()) {
            s.connect(ip, endpoint.port());
            s.setSoTimeout(timeoutMs);
            s.send(new DatagramPacket(req, req.length, ip, endpoint.port()));
            byte[] response = new byte[65507];
            DatagramPacket packet = new DatagramPacket(response, response.length);
            s.receive(packet);
            return decode(req, response, packet.getLength());
        }
    }
    static Info decode(byte[] expected, byte[] data, int length) throws IOException {
        if (length < HEADER_LENGTH + 5 || length > data.length || !Arrays.equals(expected, Arrays.copyOf(data, HEADER_LENGTH)))
            throw new IOException("Resposta não é uma consulta SA-MP válida.");
        ByteBuffer b = ByteBuffer.wrap(data, HEADER_LENGTH, length - HEADER_LENGTH).order(ByteOrder.LITTLE_ENDIAN);
        int password = Byte.toUnsignedInt(b.get());
        int players = Short.toUnsignedInt(b.getShort()), max = Short.toUnsignedInt(b.getShort());
        if (password > 1) throw new IOException("Indicador de senha inválido.");
        return new Info(password != 0, players, max, readText(b), readText(b), readText(b));
    }
    private static String readText(ByteBuffer b) throws IOException {
        if (b.remaining() < 4) throw new IOException("Resposta incompleta.");
        int n = b.getInt();
        if (n < 0 || n > b.remaining() || n > 4096) throw new IOException("Tamanho de texto inválido.");
        byte[] data = new byte[n]; b.get(data);
        return new String(data, TEXT).replaceAll("[\\p{Cc}\\p{Cf}]", " ").trim();
    }
}
