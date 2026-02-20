package cool.structures.symbols;

import cool.structures.Scope;
import cool.structures.Symbol;
import org.antlr.v4.runtime.Token;

import java.util.LinkedHashMap;

public class ClassSymbol extends IdSymbol implements Scope {
    public LinkedHashMap<String, Symbol> symbols = new LinkedHashMap<>();;
    public Scope parent;
    public ClassSymbol inheritedScope = null;
    public Token dummy;

    public ClassSymbol(String name, Scope parent, Token dummy) {
        super(name, name);

        this.parent = parent;
        this.dummy = dummy;
    }

    public void setInheritedScope(ClassSymbol scope) {
        this.inheritedScope = scope;
    }

    public ClassSymbol getInheritedScope() {
        return inheritedScope;
    }

    @Override
    public boolean add(Symbol sym) {
        if (symbols.containsKey(sym.getName())) {
            if (sym.getClass() == symbols.get(sym.getName()).getClass()) {
                return false;
            }
        }

        symbols.put(sym.getName(), sym);
        return true;
    }

    @Override
    public Symbol lookup(String str) {
        if (symbols.containsKey(str)) {
            return symbols.get(str);
        }

        if (parent != null) {
            return parent.lookup(str);
        }
        return null;
    }

    @Override
    public Scope getParent() {
        return parent;
    }
}
