package de.neunziglabs.escpos.connection;

import java.io.IOException;
import java.io.InputStream;
import java.net.InetSocketAddress;
import java.net.Socket;
import java.net.SocketTimeoutException;

/** Raw TCP connection, usually port 9100. Supports reading status. */
public class NetworkConnection implements POSConnection {
    private final String host;
    private final int port;
    private final int connectTimeoutMs;
    private Socket socket;

    public NetworkConnection(String host) {
        this(host, 9100);
    }

    public NetworkConnection(String host, int port) {
        this(host, port, 5000);
    }

    public NetworkConnection(String host, int port, int connectTimeoutMs) {
        this.host = host;
        this.port = port;
        this.connectTimeoutMs = connectTimeoutMs;
    }

    private synchronized Socket socket() throws IOException {
        if (socket == null || socket.isClosed()) {
            Socket s = new Socket();
            s.connect(new InetSocketAddress(host, port), connectTimeoutMs);
            socket = s;
        }
        return socket;
    }

    @Override
    public synchronized void write(byte[] data) throws IOException {
        socket().getOutputStream().write(data);
        socket.getOutputStream().flush();
    }

    @Override
    public synchronized byte[] read(int length, int timeoutMs) throws IOException {
        Socket s = socket();
        s.setSoTimeout(timeoutMs);
        InputStream in = s.getInputStream();
        byte[] buf = new byte[length];
        int got = 0;
        try {
            while (got < length) {
                int n = in.read(buf, got, length - got);
                if (n < 0) {
                    throw new IOException("Connection closed by printer");
                }
                got += n;
            }
        } catch (SocketTimeoutException e) {
            throw new IOException("Timed out waiting for printer response", e);
        }
        return buf;
    }

    @Override
    public boolean canRead() {
        return true;
    }

    @Override
    public synchronized void close() throws IOException {
        if (socket != null) {
            socket.close();
            socket = null;
        }
    }
}
