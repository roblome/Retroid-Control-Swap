package org.retroidswap.standalone;
final class Engine { static {System.loadLibrary("engine");} static native void prepare(int v); static native void command(int v); static native int status(); static native int stage(); static native int run(); }
