package com.s1.l2o;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


public class Start {
    private static final Logger LOG = LoggerFactory.getLogger(Start.class);

    public static void main(String[] args) {
        try {
            L2OServer server = L2OServer.getInstance();
            LOG.info("Start...");
            server.startUp();
        } catch (Exception e) {
            LOG.error(e.toString());
        }
    }
}
