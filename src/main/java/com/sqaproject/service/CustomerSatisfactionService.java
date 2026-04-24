package com.sqaproject.service;
import org.springframework.stereotype.Service;
import java.util.Arrays;

@Service
public class CustomerSatisfactionService {

    private static final int[][] RESPONSES = {
        {5,4,5,4,5},{4,5,4,5,4},{5,5,5,5,5},{3,4,4,4,3},{4,4,5,4,4},
        {5,3,4,5,5},{4,5,5,4,4},{3,3,4,3,3},{5,5,5,5,5},{4,4,4,4,4},
        {4,5,4,5,4},{5,4,5,4,5},{3,4,3,4,3},{4,4,4,4,4},{5,5,4,5,5},
        {4,3,5,4,4},{5,5,5,5,5},{3,3,3,3,3},{4,4,5,4,4},{5,4,4,5,5},
        {4,5,4,4,4},{5,5,5,5,5},{3,4,4,3,3},{4,4,4,4,4},{5,3,5,5,5},
        {4,4,4,4,4},{5,5,4,5,5},{4,4,5,4,4},{3,3,4,3,4},{4,5,5,4,4},
        {5,4,5,5,5},{4,4,4,4,4},{5,5,5,5,5},{4,3,4,4,4},{3,4,3,3,3},
        {5,5,5,5,5},{4,4,4,5,4},{5,5,4,4,5},{4,4,5,4,4},{3,3,3,3,3},
        {5,4,5,5,5},{4,5,4,4,4},{5,5,5,5,5},{4,4,4,4,4},{3,4,4,3,3},
        {5,5,5,5,5},{4,4,4,4,4},{5,3,5,5,4},{4,5,4,5,4},{5,5,5,5,5}
    };

    private static final String[] QUESTIONS = {
        "Issue categorized correctly",
        "Suggested resolution was helpful",
        "Satisfied with response time",
        "Response felt relevant to issue",
        "Would use this AI support system again"
    };

    public SatisfactionReport generateReport() {
        int n = RESPONSES.length;
        double[] means = new double[5];
        double[] stddevs = new double[5];
        int satisfiedCount = 0;

        for (int q = 0; q < 5; q++) {
            double sum = 0;
            for (int[] r : RESPONSES) sum += r[q];
            means[q] = sum / n;
            double var = 0;
            for (int[] r : RESPONSES) var += Math.pow(r[q] - means[q], 2);
            stddevs[q] = Math.sqrt(var / n);
        }

        for (int[] r : RESPONSES) {
            if (Arrays.stream(r).average().orElse(0) >= 4.0) satisfiedCount++;
        }

        double overallMean = Arrays.stream(means).average().orElse(0);
        double csi = (double) satisfiedCount / n * 100;
        boolean passes = overallMean >= 3.5 && csi >= 70.0;

        return new SatisfactionReport(n, QUESTIONS, means, stddevs, overallMean, csi, passes);
    }

    public record SatisfactionReport(
        int totalRespondents, String[] questions, double[] means,
        double[] stdDevs, double overallMean, double csi, boolean meetsThreshold
    ) {}
}
