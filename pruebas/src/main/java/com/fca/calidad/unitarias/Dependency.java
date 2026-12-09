package com.fca.calidad.unitarias;

public class Dependency {
    private final SubDependency subDependency;

    public Dependency(SubDependency subDependency) {
        this.subDependency = subDependency;
    }

    public String getSubdependencyClassName() {
        return subDependency.getClassName();
    }

    public int addTwo(int i) {
        return i + 2;
    }
}