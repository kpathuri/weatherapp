package com.weather.weatherapp.mcp;

import org.junit.jupiter.api.Test;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class InspectMcpSpecTest {

    @Test
    void reflectAsyncResourceSpec() throws Exception {
        Class<?> featuresClass = Class.forName("io.modelcontextprotocol.server.McpServerFeatures");
        Class<?>[] inner = featuresClass.getDeclaredClasses();
        System.out.println("inner classes count: " + inner.length);
        for (Class<?> c : inner) {
            System.out.println("inner: " + c.getName());
            for (Method m : c.getDeclaredMethods()) System.out.println("  method: " + m);
            for (Field f : c.getDeclaredFields()) System.out.println("  field: " + f);
            for (Constructor<?> cc : c.getDeclaredConstructors()) System.out.println("  ctor: " + cc);
        }

        // Inspect Resource, ReadResourceRequest and ReadResourceResult
        Class<?> resourceClass = Class.forName("io.modelcontextprotocol.spec.McpSchema$Resource");
        System.out.println("\nResource class: " + resourceClass);
        for (Constructor<?> cc : resourceClass.getDeclaredConstructors()) System.out.println("  resource ctor: " + cc);
        for (Field f : resourceClass.getDeclaredFields()) System.out.println("  resource field: " + f);

        Class<?> readReq = Class.forName("io.modelcontextprotocol.spec.McpSchema$ReadResourceRequest");
        System.out.println("\nReadRequest: " + readReq);
        for (Field f : readReq.getDeclaredFields()) System.out.println("  rr field: " + f);
        for (Method m : readReq.getDeclaredMethods()) System.out.println("  rr method: " + m);

        Class<?> readRes = Class.forName("io.modelcontextprotocol.spec.McpSchema$ReadResourceResult");
        System.out.println("\nReadResult: " + readRes);
        for (Constructor<?> cc : readRes.getDeclaredConstructors()) System.out.println("  rr ctor: " + cc);
        for (Field f : readRes.getDeclaredFields()) System.out.println("  rr field: " + f);

        Class<?> textContents = Class.forName("io.modelcontextprotocol.spec.McpSchema$TextResourceContents");
        System.out.println("\nTextResourceContents: " + textContents);
        for (Constructor<?> cc : textContents.getDeclaredConstructors()) System.out.println("  trc ctor: " + cc);
        for (Field f : textContents.getDeclaredFields()) System.out.println("  trc field: " + f);

        Class<?> contentClass = Class.forName("io.modelcontextprotocol.spec.McpSchema$ResourceContents");
        System.out.println("\nResourceContents class: " + contentClass);
        for (Constructor<?> cc : contentClass.getDeclaredConstructors()) System.out.println("  rc ctor: " + cc);
        for (Field f : contentClass.getDeclaredFields()) System.out.println("  rc field: " + f);

    }
}
