package com.signalstack.orchestrator.util;
import com.google.protobuf.Timestamp;
import java.time.Instant;


public class ProtoTime {
    private ProtoTime() {}

    public static Timestamp toProto(Instant instant){
        if (instant == null) {
            return Timestamp.getDefaultInstance();
        }
        return Timestamp.newBuilder().setSeconds(instant.getEpochSecond()).setNanos(instant.getNano()).build();
    }
}
