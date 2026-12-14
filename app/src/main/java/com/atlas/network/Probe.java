package com.atlas.network;
import javax.net.SocketFactory;import java.net.*;
public final class Probe {
 public static double tcp(SocketFactory factory,String host,int port,int timeout){long t=System.nanoTime();try(Socket s=factory.createSocket()){s.connect(new InetSocketAddress(host,port),timeout);return (System.nanoTime()-t)/1e6;}catch(Exception e){return -1;}}
}