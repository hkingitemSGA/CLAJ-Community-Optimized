/**
 * This file is part of CLaJ. The system that allows you to play with your friends,
 * just by creating a room, copying the link and sending it to your friends.
 * Copyright (c) 2026  Xpdustry
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <https://www.gnu.org/licenses/>.
 */

package com.xpdustry.claj.common.net.stream;

import java.io.IOException;
import java.io.FilterOutputStream;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.util.zip.InflaterOutputStream;

import arc.util.io.ByteBufferInput;
import arc.util.io.ReusableByteOutStream;

import com.xpdustry.claj.common.ClajNet;
import com.xpdustry.claj.common.packets.Packet;


/** {@link mindustry.net.Streamable.StreamBuilder}. */
public class StreamBuilder {
  /** Upper bound for decompressed stream data; protects clients and relays from zip bombs. */
  public static final int MAX_DECOMPRESSED_SIZE = 16 * 1024 * 1024;
  public final long createdAt = System.currentTimeMillis();
  public final int id;
  public final byte type;
  public final int total;
  public final boolean compressed;
  public final ReusableByteOutStream back;
  public final OutputStream stream;
  protected boolean finished;
  protected int reads;

  public StreamBuilder(StreamHead head) {
    id = head.id;
    type = head.type;
    total = head.total;
    compressed = head.compressed;
    back = new ReusableByteOutStream();
    stream = compressed ? new InflaterOutputStream(new LimitedOutputStream(back, MAX_DECOMPRESSED_SIZE)) : back;
  }

  public int size() {
    return reads;
  }

  public float progress() {
    return (float)size() / total;
  }

  public boolean isDone() {
    return finished || size() >= total;
  }

  public boolean isExpired(long now) {
    return !finished && now - createdAt > 60_000L;
  }

  /** Sets finish state and closes stream. */
  public void finish() {
    finished = true;
    try { stream.close(); }
    catch (IOException e) { throw new RuntimeException(e); }
  }

  public void add(StreamChunk chunk) {
    if (chunk.id != id) throw new IllegalArgumentException("wrong chunk id: " + chunk.id + "!=" + id);
    add(chunk.data);
    if (chunk.last) finish();
  }

  public void add(byte[] bytes) {
    try {
      stream.write(bytes);
      reads += bytes.length;
    } catch (IOException e) { throw new RuntimeException(e); }
  }

  private static final class LimitedOutputStream extends FilterOutputStream {
    private final long limit;
    private long written;

    LimitedOutputStream(OutputStream out, long limit) {
      super(out);
      this.limit = limit;
    }

    private void check(long amount) throws IOException {
      if (amount < 0 || written + amount > limit) throw new IOException("Decompressed stream too large");
    }

    @Override
    public void write(int b) throws IOException {
      check(1);
      out.write(b);
      written++;
    }

    @Override
    public void write(byte[] b, int off, int len) throws IOException {
      check(len);
      out.write(b, off, len);
      written += len;
    }
  }

  @SuppressWarnings("unchecked")
  public <T extends Packet> T build() {
    Packet packet = ClajNet.newPacket(type);
    packet.read(new ByteBufferInput(ByteBuffer.wrap(back.getBytes(), 0, back.size())));
    return (T)packet;
  }
}
