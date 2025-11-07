package com.simplecpp.compiler.frontend;

import com.simplecpp.compiler.ast.AstBuilder;
import com.simplecpp.compiler.ast.AstProgram;
import com.simplecpp.compiler.grammar.MiniCppLexer;
import com.simplecpp.compiler.grammar.MiniCppParser;
import com.simplecpp.compiler.util.Diagnostics;
import org.antlr.v4.runtime.*;
import org.antlr.v4.runtime.misc.ParseCancellationException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class Frontend {

    public static boolean checkSyntax(Path path, Diagnostics diags) throws IOException {
        String input = Files.readString(path);
        ParserArtifacts artifacts = buildParser(CharStreams.fromString(input), diags, false);
        artifacts.parser().program();
        return !diags.hasErrors();
    }

    public static AstProgram parseToAst(Path path, Diagnostics diags) throws IOException {
        String input = Files.readString(path);
        return parseToAst(CharStreams.fromString(input), diags);
    }

    public static AstProgram parseSource(String source, Diagnostics diags) throws IOException {
        return parseToAst(CharStreams.fromString(source), diags);
    }

    private static AstProgram parseToAst(CharStream chars, Diagnostics diags) throws IOException {
        ParserArtifacts artifacts = buildParser(chars, diags, true);

        MiniCppParser.ProgramContext tree;
        try {
            tree = artifacts.parser().program();
        } catch (ParseCancellationException ex) {
            diags.throwIfErrors();
            throw ex;
        }

        AstBuilder builder = new AstBuilder(artifacts.tokens());
        return builder.visitProgram(tree);
    }

    private static ParserArtifacts buildParser(CharStream chars, Diagnostics diags, boolean bail) {
        MiniCppLexer lexer = createLexer(chars, diags);
        CommonTokenStream tokens = new CommonTokenStream(lexer);
        MiniCppParser parser = new MiniCppParser(tokens);
        parser.removeErrorListeners();
        parser.addErrorListener(new NiceSyntaxErrorListener(diags));
        parser.setErrorHandler(bail ? new BailErrorStrategy() : new DefaultErrorStrategy());
        return new ParserArtifacts(parser, tokens);
    }

    private static MiniCppLexer createLexer(CharStream chars, Diagnostics diags) {
        MiniCppLexer lexer = new MiniCppLexer(chars);
        lexer.removeErrorListeners();
        lexer.addErrorListener(new BaseErrorListener() {
            @Override public void syntaxError(Recognizer<?, ?> r, Object o, int line, int col, String msg, RecognitionException e) {
                diags.error(line, col, "Lexical error: " + msg);
            }
        });
        return lexer;
    }

    private record ParserArtifacts(MiniCppParser parser, CommonTokenStream tokens) {}
}