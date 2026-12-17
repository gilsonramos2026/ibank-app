package com.ibank.security.webauth;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Decodificador CBOR minimo (RFC 8949), suficiente para attestationObject e chave publica COSE do WebAuthn.
 * Tipos devolvidos: Long, byte[], String, List&lt;Object&gt;, Map&lt;Object,Object&gt;, Boolean e null.
 * Nao suporta tamanho indefinido nem ponto flutuante (o WebAuthn nao usa).
 */
final class Cbor {

    private static final int MAX_DEPTH = 8;

    private Cbor() {}

    static final class Reader {

        private final byte[] buf;
        private int pos;

        Reader(byte[] buf, int offset) {
            this.buf = buf;
            this.pos = offset;
        }

        int position() {
            return pos;
        }

        Object read() {
            return read(0);
        }

        private Object read(int depth) {
            if (depth > MAX_DEPTH) {
                throw new WebAuthnException("CBOR nesting too deep");
            }
            int initial = u8();
            int major = initial >> 5;
            int info = initial & 0x1f;
            switch (major) {
                case 0:
                    return length(info);
                case 1:
                    return -1L - length(info);
                case 2:
                    return take(boundedLength(info));
                case 3:
                    return new String(take(boundedLength(info)), StandardCharsets.UTF_8);
                case 4: {
                    int n = boundedLength(info);
                    List<Object> list = new ArrayList<>(n);
                    for (int i = 0; i < n; i++) {
                        list.add(read(depth + 1));
                    }
                    return list;
                }
                case 5: {
                    int n = boundedLength(info);
                    Map<Object, Object> map = new LinkedHashMap<>();
                    for (int i = 0; i < n; i++) {
                        Object key = read(depth + 1);
                        Object value = read(depth + 1);
                        if (map.containsKey(key)) {
                            throw new WebAuthnException("CBOR map has duplicate keys");
                        }
                        map.put(key, value);
                    }
                    return map;
                }
                case 6: // tag: ignora o numero da tag e le o valor
                    length(info);
                    return read(depth + 1);
                default: // 7
                    if (info == 20) return Boolean.FALSE;
                    if (info == 21) return Boolean.TRUE;
                    if (info == 22 || info == 23) return null;
                    throw new WebAuthnException("Unsupported CBOR simple/float value");
            }
        }

        private long length(int info) {
            if (info < 24) return info;
            switch (info) {
                case 24:
                    return u8();
                case 25:
                    return ((long) u8() << 8) | u8();
                case 26:
                    return ((long) u8() << 24) | ((long) u8() << 16) | ((long) u8() << 8) | u8();
                case 27: {
                    long v = 0;
                    for (int i = 0; i < 8; i++) {
                        v = (v << 8) | u8();
                    }
                    if (v < 0) throw new WebAuthnException("CBOR integer too large");
                    return v;
                }
                default:
                    throw new WebAuthnException("Unsupported CBOR length encoding");
            }
        }

        /** Tamanho de bytes/texto/colecao: nunca maior que o que sobra no buffer (cada item ocupa >= 1 byte). */
        private int boundedLength(int info) {
            long n = length(info);
            if (n < 0 || n > buf.length - pos) {
                throw new WebAuthnException("CBOR length out of range");
            }
            return (int) n;
        }

        private int u8() {
            if (pos >= buf.length) {
                throw new WebAuthnException("Unexpected end of CBOR data");
            }
            return buf[pos++] & 0xff;
        }

        private byte[] take(int n) {
            byte[] out = Arrays.copyOfRange(buf, pos, pos + n);
            pos += n;
            return out;
        }
    }
}

