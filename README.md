# BareFlow Filesystem Resolver

A filesystem-based `FlowDefinitionResolver` implementation for **BareFlow**.  
This plugin allows BareFlow to load flow definitions directly from a directory  
as `.yaml` or `.yml` files.

This module is intentionally minimal and fully aligned with BareFlow’s philosophy:
**pure core, extensible edges, zero hidden behavior.**

---

## ✨ Features

- Load flow definitions from a filesystem directory  
- Supports both `.yaml` and `.yml` extensions  
- Throws an error if both exist to avoid ambiguity  
- Uses BareFlow’s official `FlowYamlParser`  
- Zero caching, zero magic — predictable and transparent  
- Designed as a standalone plugin (not part of core/runtime)

---

## 📦 Installation

Add the dependency to your Maven project:

```xml
<dependency>
    <groupId>run.bareflow</groupId>
    <artifactId>bareflow-plugin-resolver-filesystem</artifactId>
    <version>1.0.0</version>
</dependency>
```

You also need:

```xml
<dependency>
    <groupId>run.bareflow</groupId>
    <artifactId>bareflow-core</artifactId>
    <version>${bareflow.version}</version>
</dependency>

<dependency>
    <groupId>run.bareflow</groupId>
    <artifactId>bareflow-runtime</artifactId>
    <version>${bareflow.version}</version>
</dependency>
```

## 📁 Directory Structure Example

```
flows/
  ├── hello.yaml
  └── user-registration.yml
```

## 🧩 Usage Example

```Java
import run.bareflow.plugin.resolver.filesystem.FileSystemFlowDefinitionResolver;
import run.bareflow.runtime.parser.FlowYamlParser;
import run.bareflow.runtime.executor.FlowExecutor;
import run.bareflow.runtime.invoker.DefaultStepInvoker;
import run.bareflow.runtime.resolver.DefaultModuleResolver;
import run.bareflow.core.engine.StepEvaluator;
import run.bareflow.core.engine.DefaultStepEvaluator;

Path baseDir = Path.of("flows");
FlowYamlParser parser = new FlowYamlParser();

var resolver = new FileSystemFlowDefinitionResolver(baseDir, parser);
var evaluator = new DefaultStepEvaluator();
var moduleResolver = new DefaultModuleResolver("modules");
var invoker = new DefaultStepInvoker(moduleResolver);

var executor = new FlowExecutor(resolver, evaluator, invoker);

var result = executor.execute("hello", Map.of("name", "John"));
System.out.println(result.getContext().view());
```

## 🛠 How It Works

`FileSystemFlowDefinitionResolver` resolves:

```
flowName → baseDir/flowName.yaml
flowName → baseDir/flowName.yml
```

Rules:

- If a `.yaml` file exists → use it  
- If a `.yml` file exists → use it  
- If both exist → throw an exception (to avoid ambiguity)  
- If neither exists → throw an exception  

These rules preserve BareFlow’s principles of transparency and predictability.

## 🧭 Philosophy

This plugin follows BareFlow’s core principles:

- Minimal core, extensible edges
- No hidden behavior
- Predictable and transparent execution
- I/O concerns belong outside the core

The filesystem resolver is intentionally simple so that
applications can build their own resolvers (HTTP, DB, S3, Git, encrypted YAML, etc.)
without being constrained by the framework.

# 📄 License
Released under the MIT License.
