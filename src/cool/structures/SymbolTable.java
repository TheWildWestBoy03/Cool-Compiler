package cool.structures;

import java.io.File;
import java.lang.reflect.Method;

import cool.structures.symbols.ClassSymbol;
import cool.structures.symbols.IdSymbol;
import cool.structures.symbols.MethodSymbol;
import org.antlr.v4.runtime.*;

import cool.compiler.Compiler;
import cool.parser.CoolParser;

public class SymbolTable {
    public static Scope globals;
    
    private static boolean semanticErrors;
    
    public static void defineBasicClasses() {
        globals = new DefaultScope(null);
        semanticErrors = false;
        
        // adding primitive type classes in global scope
        globals.add(new ClassSymbol("Int", null, null));
        globals.add(new ClassSymbol("String", null, null));
        globals.add(new ClassSymbol("Bool", null, null));
        globals.add(new ClassSymbol("IO", null, null));
        globals.add(new ClassSymbol("Object", null, null));

        // adding object specific methods in the global scope
        globals.add(new MethodSymbol("abort", null, "Object", 0));
        globals.add(new MethodSymbol("copy", null, "SELF_TYPE", 0));
        globals.add(new MethodSymbol("type_name", null, "String", 0));

        ClassSymbol stringClass = (ClassSymbol) globals.lookup("String");
        stringClass.add(new MethodSymbol("length", stringClass, "Int", 0));
        stringClass.add(new MethodSymbol("concat", stringClass, "String", 1));
        stringClass.add(new MethodSymbol("substr", stringClass, "String", 2));

        ClassSymbol ioClass = (ClassSymbol) globals.lookup("IO");
        ioClass.add(new MethodSymbol("in_string", ioClass, "String", 0));
        ioClass.add(new MethodSymbol("in_int", ioClass, "Int", 0));
        ioClass.add(new MethodSymbol("out_string", ioClass, "A", 1));
        ioClass.add(new MethodSymbol("out_int", ioClass, "A", 1));

        MethodSymbol outStringMethod = (MethodSymbol) ioClass.lookup("out_string");
        outStringMethod.add(new IdSymbol("x", "String"));

        MethodSymbol outIntMethod = (MethodSymbol) ioClass.lookup("out_int");
        outIntMethod.add(new IdSymbol("x", "Int"));

        MethodSymbol concatMethod = (MethodSymbol) stringClass.lookup("concat");
        MethodSymbol substrMethod = (MethodSymbol) stringClass.lookup("substr");

        concatMethod.add(new IdSymbol("s", "String"));
        substrMethod.add(new IdSymbol("i", "Int"));
        substrMethod.add(new IdSymbol("l", "Int"));
    }
    
    /**
     * Displays a semantic error message.
     * 
     * @param ctx Used to determine the enclosing class context of this error,
     *            which knows the file name in which the class was defined.
     * @param info Used for line and column information.
     * @param str The error message.
     */
    public static void error(ParserRuleContext ctx, Token info, String str) {
        while (! (ctx.getParent() instanceof CoolParser.ProgramContext))
            ctx = ctx.getParent();
        
        String message = "\"" + new File(Compiler.fileNames.get(ctx)).getName()
                + "\", line " + info.getLine()
                + ":" + (info.getCharPositionInLine() + 1)
                + ", Semantic error: " + str;
        
        System.err.println(message);
        
        semanticErrors = true;
    }
    
    public static void error(String str) {
        String message = "Semantic error: " + str;
        
        System.err.println(message);
        
        semanticErrors = true;
    }
    
    public static boolean hasSemanticErrors() {
        return semanticErrors;
    }
}
