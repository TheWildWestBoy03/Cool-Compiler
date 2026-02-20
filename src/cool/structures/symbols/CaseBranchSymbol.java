package cool.structures.symbols;

import cool.structures.Scope;
import cool.structures.Symbol;

import java.util.LinkedHashMap;

public class CaseBranchSymbol extends IdSymbol implements Scope {
    public LinkedHashMap<String, Symbol> symbols = new LinkedHashMap<>();;
    public Scope parent;

    public CaseBranchSymbol(String name, Scope parent, String type) {
        super(name, type);

        this.parent = parent;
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
        if (symbols.containsKey(str)) {
            return symbols.get(str);
        }

        return parent.lookup(str);
    }

    @Override
    public Scope getParent() {
        return parent;
    }
}
