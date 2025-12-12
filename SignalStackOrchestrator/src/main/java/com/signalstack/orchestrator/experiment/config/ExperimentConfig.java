package com.signalstack.orchestrator.experiment.config;

import java.util.List;
import java.util.Map;

public class ExperimentConfig {

    private List<String> symbols;
    private String timeframe;
    private String startDate; // "YYYY-MM-DD"
    private List<Map<String, String>> params;

    public List<String> getSymbols() {
        return symbols;
    }

    public void setSymbols(List<String> symbols) {
        this.symbols = symbols;
    }

    public String getTimeframe() {
        return timeframe;
    }

    public void setTimeframe(String timeframe) {
        this.timeframe = timeframe;
    }

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = startDate;
    }

    public List<Map<String, String>> getParams() {
        return params;
    }

    public void setParams(List<Map<String, String>> params) {
        this.params = params;
    }
}
