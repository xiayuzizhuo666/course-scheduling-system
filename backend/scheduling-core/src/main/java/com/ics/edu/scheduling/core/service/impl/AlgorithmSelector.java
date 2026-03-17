package com.ics.edu.scheduling.core.service.impl;

import com.ics.edu.scheduling.core.model.EnhancedScheduleResult;
import com.ics.edu.scheduling.core.model.SchedulingConfig;
import com.ics.edu.scheduling.core.model.ScheduleProblem;
import com.ics.edu.scheduling.core.service.EnhancedScheduleSolverService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

@Service
public class AlgorithmSelector {

    private final List<EnhancedScheduleSolverService> solvers;
    private final Random random = new Random();
    
    private String defaultAlgorithm = "GREEDY";
    private double grayReleaseRatio = 0.0;

    public AlgorithmSelector(List<EnhancedScheduleSolverService> solvers) {
        this.solvers = solvers;
    }

    public EnhancedScheduleResult solve(String semesterId, ScheduleProblem problem, 
                                         SchedulingConfig config, String algorithmType) {
        EnhancedScheduleSolverService solver = selectSolver(algorithmType);
        return solver.solve(semesterId, problem, config);
    }

    public EnhancedScheduleResult solveWithDefault(String semesterId, ScheduleProblem problem, 
                                                    SchedulingConfig config) {
        return solve(semesterId, problem, config, defaultAlgorithm);
    }

    public EnhancedScheduleResult solveWithGrayRelease(String semesterId, ScheduleProblem problem, 
                                                        SchedulingConfig config, String newAlgorithm) {
        if (random.nextDouble() < grayReleaseRatio) {
            return solve(semesterId, problem, config, newAlgorithm);
        } else {
            return solve(semesterId, problem, config, defaultAlgorithm);
        }
    }

    public AlgorithmComparisonResult compareAlgorithms(String semesterId, ScheduleProblem problem, 
                                                        SchedulingConfig config, List<String> algorithmTypes) {
        List<AlgorithmResult> results = new ArrayList<>();
        
        for (String algorithmType : algorithmTypes) {
            long startTime = System.currentTimeMillis();
            try {
                EnhancedScheduleSolverService solver = selectSolver(algorithmType);
                EnhancedScheduleResult result = solver.solve(semesterId, problem, config);
                long computationTime = System.currentTimeMillis() - startTime;
                
                results.add(new AlgorithmResult(
                    algorithmType,
                    solver.getAlgorithmName(),
                    result,
                    computationTime,
                    true,
                    null
                ));
            } catch (Exception e) {
                results.add(new AlgorithmResult(
                    algorithmType,
                    getAlgorithmName(algorithmType),
                    null,
                    0,
                    false,
                    e.getMessage()
                ));
            }
        }
        
        AlgorithmResult best = results.stream()
            .filter(AlgorithmResult::success)
            .filter(r -> r.result() != null)
            .max(Comparator.comparingDouble(r -> r.result().qualityReport().overallScore()))
            .orElse(null);
        
        return new AlgorithmComparisonResult(semesterId, results, best);
    }

    private EnhancedScheduleSolverService selectSolver(String algorithmType) {
        if (algorithmType == null || algorithmType.isEmpty()) {
            algorithmType = defaultAlgorithm;
        }
        
        final String finalType = algorithmType;
        return solvers.stream()
            .filter(s -> s.getAlgorithmType().equals(finalType))
            .findFirst()
            .orElseThrow(() -> new IllegalArgumentException("未找到算法类型: " + finalType));
    }

    private String getAlgorithmName(String algorithmType) {
        return solvers.stream()
            .filter(s -> s.getAlgorithmType().equals(algorithmType))
            .map(EnhancedScheduleSolverService::getAlgorithmName)
            .findFirst()
            .orElse(algorithmType);
    }

    public List<AlgorithmInfo> getAvailableAlgorithms() {
        return solvers.stream()
            .map(s -> new AlgorithmInfo(
                s.getAlgorithmType(),
                s.getAlgorithmName(),
                s.supportsMultiObjective(),
                s.getRecommendedMaxIterations()
            ))
            .toList();
    }

    public void setDefaultAlgorithm(String algorithmType) {
        this.defaultAlgorithm = algorithmType;
    }

    public String getDefaultAlgorithm() {
        return defaultAlgorithm;
    }

    public void setGrayReleaseRatio(double ratio) {
        this.grayReleaseRatio = Math.max(0, Math.min(1, ratio));
    }

    public double getGrayReleaseRatio() {
        return grayReleaseRatio;
    }

    public record AlgorithmResult(
        String algorithmType,
        String algorithmName,
        EnhancedScheduleResult result,
        long computationTimeMs,
        boolean success,
        String errorMessage
    ) {}

    public record AlgorithmComparisonResult(
        String semesterId,
        List<AlgorithmResult> results,
        AlgorithmResult bestResult
    ) {
        public Map<String, Object> toSummary() {
            Map<String, Object> summary = new HashMap<>();
            summary.put("semesterId", semesterId);
            summary.put("algorithmCount", results.size());
            
            List<Map<String, Object>> algorithmSummaries = new ArrayList<>();
            for (AlgorithmResult r : results) {
                Map<String, Object> algSummary = new HashMap<>();
                algSummary.put("algorithmType", r.algorithmType());
                algSummary.put("algorithmName", r.algorithmName());
                algSummary.put("success", r.success());
                algSummary.put("computationTimeMs", r.computationTimeMs());
                if (r.result() != null) {
                    algSummary.put("overallScore", r.result().qualityReport().overallScore());
                    algSummary.put("hardConflicts", r.result().qualityReport().hardConflictCount());
                }
                if (r.errorMessage() != null) {
                    algSummary.put("errorMessage", r.errorMessage());
                }
                algorithmSummaries.add(algSummary);
            }
            summary.put("algorithms", algorithmSummaries);
            
            if (bestResult() != null) {
                summary.put("recommendedAlgorithm", bestResult().algorithmType());
            }
            
            return summary;
        }
    }

    public record AlgorithmInfo(
        String type,
        String name,
        boolean supportsMultiObjective,
        int recommendedMaxIterations
    ) {}
}
