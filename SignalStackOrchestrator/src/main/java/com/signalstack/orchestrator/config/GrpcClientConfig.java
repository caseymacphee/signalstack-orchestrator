package com.signalstack.orchestrator.config;

import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import signalstack.v1.BacktestServiceGrpc;
import org.springframework.beans.factory.annotation.Value;


@Configuration
public class GrpcClientConfig {


    @Value("${backtest.grpc.host}")
    private String backtestHost;

    @Value("${backtest.grpc.port}")
    private int backtestPort;

    @Bean
    public ManagedChannel backtestChannel() {
        return ManagedChannelBuilder.forAddress(backtestHost, backtestPort)
            .usePlaintext()
            .build();
    }
    @Bean
    public BacktestServiceGrpc.BacktestServiceBlockingStub backtestBlockingStub(
        ManagedChannel backtestChannel
    ) {
        return BacktestServiceGrpc.newBlockingStub(backtestChannel);
    }
}
