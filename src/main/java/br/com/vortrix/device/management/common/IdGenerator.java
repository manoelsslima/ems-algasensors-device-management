package br.com.vortrix.device.management.common;

import io.hypersistence.tsid.TSID;

import java.util.Optional;

/**
 * In production, it's necessary seed tsid.node and tsid.node.count.
 */
public class IdGenerator {

    private static final TSID.Factory tsidFactory;

    public static final String TSID_NODE = "tsid.node";

    static {
        Optional.ofNullable(System.getenv(TSID_NODE))
                .ifPresent(tsidNode -> System.setProperty(TSID_NODE, tsidNode));
        Optional.ofNullable(System.getenv(TSID_NODE))
                .ifPresent(tsidNodeCount -> System.setProperty("tsid.node.count", tsidNodeCount));

        tsidFactory = TSID.Factory.builder().build();
    }

    private IdGenerator() {
    }

    public static TSID generateTSID() {
        return tsidFactory.generate();
    }
}
