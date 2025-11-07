package com.simplecpp.compiler.pipeline;

import com.simplecpp.compiler.ast.AstProgram;
import com.simplecpp.compiler.frontend.Frontend;
import com.simplecpp.compiler.ir.LLVMEmitter;
import com.simplecpp.compiler.optimize.ConstantFolder;
import com.simplecpp.compiler.sema.ReadUsageAnalyzer;
import com.simplecpp.compiler.sema.SemanticAnalyzer;
import com.simplecpp.compiler.util.Diagnostics;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;

public final class CompilerPipeline {

    public record CompilationResult(AstProgram program, String llvmIr) {}

    private CompilerPipeline() {}

    public static CompilationResult compile(Path inputPath, Diagnostics diags) throws IOException {
        AstProgram program = Frontend.parseToAst(inputPath, diags);
        diags.throwIfErrors();

        SemanticAnalyzer sema = new SemanticAnalyzer(diags);
        sema.analyze(program);
        diags.throwIfErrors();

        ConstantFolder.fold(program);

        Set<String> varsEverRead = new ReadUsageAnalyzer().collect(program);
        LLVMEmitter emitter = new LLVMEmitter(varsEverRead);
        String irModule = emitter.emitModule(program);
        return new CompilationResult(program, irModule);
    }

    public static CompilationResult compileSource(String source, Diagnostics diags) throws IOException {
        AstProgram program = Frontend.parseSource(source, diags);
        diags.throwIfErrors();

        SemanticAnalyzer sema = new SemanticAnalyzer(diags);
        sema.analyze(program);
        diags.throwIfErrors();

        ConstantFolder.fold(program);

        Set<String> varsEverRead = new ReadUsageAnalyzer().collect(program);
        LLVMEmitter emitter = new LLVMEmitter(varsEverRead);
        String irModule = emitter.emitModule(program);
        return new CompilationResult(program, irModule);
    }
}