package com.artem.artemecgdevice.helper.enumeration;

public enum EcgCommand {
    startECG,
    stopECG,
    pairECG;

    public byte[] getBytes() {
        switch (this) {
            case startECG:
                return ("{\"CMD\":\"start\"}" + "\n").getBytes();
            case stopECG:
                return ("{\"CMD\":\"stop\"}" + "\n").getBytes();
            case pairECG:
                return ("2345").getBytes();
            default:
                return ("").getBytes();
        }
    }
}
