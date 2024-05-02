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

    public String getName() {
        switch (this) {
            case startECG:
                return ("{\"CMD\":\"start\"}" + "\n");
            case stopECG:
                return ("{\"CMD\":\"stop\"}" + "\n");
            case pairECG:
                return ("2345");
            default:
                return ("");
        }
    }
}
