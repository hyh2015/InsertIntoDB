package com.s1.utils;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.util.Arrays;

public class FileReader {
    private FileChannel fileChannel;
    private String charset;
    private ByteBuffer byteBuffer;
    private int bufferSize;

    public FileReader(FileChannel fileChannel, String charset, int bufferSize) {
        this.fileChannel = fileChannel;
        this.charset = charset;
        this.bufferSize = bufferSize;
    }

    public String readline() throws IOException {
        if (byteBuffer == null) {
            byteBuffer = ByteBuffer.allocate(bufferSize);
            int len = fileChannel.read(byteBuffer);
            if (len == -1) {
                return null;
            }

            byteBuffer.flip();
        }

        byte[] bb = new byte[bufferSize];

        int i = 0;

        while (true) {
            while (byteBuffer.hasRemaining()) {
                byte b = byteBuffer.get();
                if ('\r' == b || '\n' == b) {
                    if (byteBuffer.hasRemaining()) {
                        byte n = byteBuffer.get();
                        if ('\n' != n) {
                            byteBuffer.position(byteBuffer.position() - 1);
                        }
                    } else {
                        byteBuffer.clear();
                        int len = fileChannel.read(byteBuffer);
                        byteBuffer.flip();
                        if (len != -1) {
                            byte n = byteBuffer.get();
                            if ('\n' != n) {
                                byteBuffer.position(byteBuffer.position() - 1);
                            }
                        }
                    }
                    return new String(bb, 0, i, charset);
                } else {
                    if (i >= bb.length) {
                        bb = Arrays.copyOf(bb, bb.length + bufferSize + 1);
                    }

                    bb[i++] = b;
                }
            }

            byteBuffer.clear();
            int len = fileChannel.read(byteBuffer);
            byteBuffer.flip();
            if (len == -1 && i == 0) {
                return null;
            }
        }
    }

    public void close() throws IOException {
        this.fileChannel.close();
    }
}
