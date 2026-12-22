package de.neunziglabs.escpos.connection;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.List;

/** Keeps every job in memory; {@code responses} are returned by {@link #read}. For tests. */
public class MockConnection implements POSConnection {
    private final List<byte[]> jobs = Collections.synchronizedList(new ArrayList<>());
    private final Deque<Integer> responses = new ArrayDeque<>();

    public MockConnection(int... responses) {
        for (int r : responses) {
            this.responses.add(r & 0xFF);
        }
    }

    @Override
    public void write(byte[] data) {
        jobs.add(data.clone());
    }

    @Override
    public synchronized byte[] read(int length, int timeoutMs) throws IOException {
        if (responses.size() < length) {
            throw new IOException("MockConnection has no more responses");
        }
        byte[] out = new byte[length];
        for (int i = 0; i < length; i++) {
            out[i] = (byte) (int) responses.poll();
        }
        return out;
    }

    @Override
    public boolean canRead() {
        return true;
    }

    public List<byte[]> getJobs() {
        return jobs;
    }

    public byte[] getLastJob() {
        return jobs.isEmpty() ? null : jobs.get(jobs.size() - 1);
    }
}
