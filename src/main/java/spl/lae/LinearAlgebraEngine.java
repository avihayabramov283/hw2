package spl.lae;

import parser.*;
import memory.*;
import scheduling.*;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class LinearAlgebraEngine {

    private SharedMatrix leftMatrix = new SharedMatrix();
    private SharedMatrix rightMatrix = new SharedMatrix();
    private TiredExecutor executor;

    public LinearAlgebraEngine(int numThreads) {
        executor = new TiredExecutor(numThreads);
        // TODO: create executor with given thread count
    }

    public ComputationNode run(ComputationNode computationRoot) {
        computationRoot.associativeNesting();
        ComputationNode resolvable;
        while((resolvable = computationRoot.findResolvable()) != null)
            loadAndCompute(resolvable);

        try{
            executor.shutdown();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        return computationRoot;
        // TODO: resolve computation tree step by step until final matrix is produced
    }

    public void loadAndCompute(ComputationNode node) {
        List<ComputationNode> children = node.getChildren();

        leftMatrix = new SharedMatrix(children.get(0).getMatrix());

        boolean isUnary = (node.getNodeType() == ComputationNodeType.NEGATE ||
                node.getNodeType() == ComputationNodeType.TRANSPOSE);

        if (!isUnary) {
            if(children.size() < 2)
                throw new IllegalArgumentException();

            rightMatrix = new SharedMatrix(children.get(1).getMatrix());
        }

        List<Runnable> tasks;
        switch (node.getNodeType()) {
            case ADD:
                tasks = createAddTasks();
                break;
            case MULTIPLY:
                tasks = createMultiplyTasks();
                break;
            case NEGATE:
                tasks = createNegateTasks();
                break;
            case TRANSPOSE:
                tasks = createTransposeTasks();
                break;
            default:
                throw new IllegalStateException("Unsupported node type: " + node.getNodeType());
        }

        executor.submitAll(tasks);

        node.resolve(leftMatrix.readRowMajor());
        // TODO: load operand matrices
        // TODO: create compute tasks & submit tasks to executor
    }

    public List<Runnable> createAddTasks() {
        if(leftMatrix.length() != rightMatrix.length())
            throw new IllegalArgumentException();

        List<Runnable> tasks = new ArrayList<>();

        int task_num = leftMatrix.length();

        for (int i = 0; i < task_num; i++) {
            int idx = i;
            tasks.add(() -> {
                SharedVector v1 = leftMatrix.get(idx);
                v1.add(rightMatrix.get(idx));
            });
        }
        return tasks;
        // TODO: return tasks that perform row-wise addition
    }

    public List<Runnable> createMultiplyTasks() {
        List<Runnable> tasks = new ArrayList<>();

        int task_num = leftMatrix.length();

        for (int i = 0; i < task_num; i++) {
            int idx = i;
            tasks.add(() -> {
                SharedVector v1 = leftMatrix.get(idx);
                v1.vecMatMul(rightMatrix);
            });
        }
        return tasks;
        // TODO: return tasks that perform row × matrix multiplication
    }

    public List<Runnable> createNegateTasks() {
        List<Runnable> tasks = new ArrayList<>();

        int task_num = leftMatrix.length();

        for (int i = 0; i < task_num; i++) {
            int idx = i;
            tasks.add(() -> {
                leftMatrix.get(idx).negate();
            });
        }
        return tasks;
        // TODO: return tasks that negate rows
    }

    public List<Runnable> createTransposeTasks() {
        List<Runnable> tasks = new ArrayList<>();

        int task_num = leftMatrix.length();

        for (int i = 0; i < task_num; i++) {
            int idx = i;
            tasks.add(() -> {
                leftMatrix.get(idx).transpose();
            });
        }

        return tasks;
        // TODO: return tasks that transpose rows
    }

    public String getWorkerReport() {
        // TODO: return summary of worker activity
        return executor.getWorkerReport();
    }
}
