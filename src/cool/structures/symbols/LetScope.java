package cool.structures.symbols;

import cool.structures.Scope;
import cool.structures.Symbol;

import java.util.LinkedHashMap;

public class LetScope implements Scope {
    public LinkedHashMap<String, Symbol> symbols = new LinkedHashMap<>();;
    public Scope parent;

    public LetScope(Scope currentScope) {
        this.parent = currentScope;
    }

    @Override
    public boolean add(Symbol sym) {
        if (symbols.containsKey(sym.getName())) {
            return false;
        }

        symbols.put(sym.getName(), sym);
        return true;
    }

    @Override
    public Symbol lookup(String str) {
        if (symbols.containsKey(str) && !symbols.get(str).getError()) {
            return symbols.get(str);
        }

        return parent.lookup(str);
    }

    @Override
    public Scope getParent() {
        return parent;
    }
}
