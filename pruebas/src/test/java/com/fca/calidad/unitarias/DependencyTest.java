package com.fca.calidad.unitarias;

import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class DependencyTest {
    private SubDependency subDependency;
    private Dependency dependency;

    @BeforeEach
    void setUp() {
        subDependency = mock(SubDependency.class);
        dependency = new Dependency(subDependency);
    }

    @Test
    void testSubDependencyClassName() {
        when(subDependency.getClassName()).thenReturn("SubDependency");
        assertThat(dependency.getSubdependencyClassName(), is("SubDependency"));
    }

    @Test
    void testAddTwo() {
        assertThat(dependency.addTwo(3), is(5));
    }
}
