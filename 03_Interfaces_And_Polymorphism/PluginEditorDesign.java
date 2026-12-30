import java.util.*;

/**
 * Problem: Design a plugin system (`EditorPlugin` + concrete plugins) used by
 * `PluginEditor` so text transformations can be chained in installation order.
 *
 * Key OOP Concepts & Why They Are Used Here:
 * 1. Interface (`EditorPlugin`) — Defining a Pure Behavioral Contract:
 *    - Why an `interface` instead of `if/else` in `run()`?
 *      If `PluginEditor.run()` checked plugin names with `if (name.equals("upper")) ...`,
 *      every new plugin would force us to modify `run()`. By programming to an
 *      interface, `PluginEditor` only knows the contract (`name()`, `execute(text)`),
 *      never the concrete class.
 *    - Why an `interface` instead of an `abstract class`?
 *      All three plugins share zero state (fields) and zero shared code—only a
 *      common capability. An `interface` expresses a pure "can-do" contract without
 *      forcing an inheritance hierarchy.
 * 2. Polymorphism (Dynamic Dispatch):
 *    - `List<EditorPlugin>` holds `UpperPlugin`, `TrimPlugin`, and `ExclaimPlugin`
 *      objects uniformly. When `run()` calls `p.execute(out)`, the JVM dispatches
 *      the call to the actual runtime object's implementation.
 * 3. Open/Closed Principle (OCP):
 *    - The system is open for extension (add a new class implementing `EditorPlugin`)
 *      and closed for modification (`PluginEditor.run()` never needs to change).
 * 4. Pipeline / Chain of Responsibility (Order-Dependent Composition):
 *    - Each plugin transforms the output of the previous plugin, so installation
 *      order directly determines the final result.
 */
interface EditorPlugin {
    /**
     * @return the unique identifier used to install and list this plugin
     */
    String name();

    /**
     * Transforms the given text and returns the result.
     *
     * @param text input string (possibly transformed by an earlier plugin)
     * @return transformed string
     */
    String execute(String text);
}

/**
 * Concrete plugin that converts text to uppercase.
 */
class UpperPlugin implements EditorPlugin {
    @Override
    public String name() {
        return "upper";
    }

    @Override
    public String execute(String text) {
        return text.toUpperCase();
    }
}

/**
 * Concrete plugin that strips leading and trailing whitespace.
 */
class TrimPlugin implements EditorPlugin {
    @Override
    public String name() {
        return "trim";
    }

    @Override
    public String execute(String text) {
        return text.trim();
    }
}

/**
 * Concrete plugin that appends an exclamation mark to the text.
 */
class ExclaimPlugin implements EditorPlugin {
    @Override
    public String name() {
        return "exclaim";
    }

    @Override
    public String execute(String text) {
        return text + "!";
    }
}

class PluginEditor {
    // Stores plugins via the interface type so PluginEditor stays decoupled from concrete classes
    private final List<EditorPlugin> installed = new ArrayList<>();

    public PluginEditor() {
    }

    private EditorPlugin create(String name) {
        EditorPlugin[] available = {
            new UpperPlugin(), new TrimPlugin(), new ExclaimPlugin()
        };
        for (EditorPlugin plugin : available) {
            if (plugin.name().equals(name)) {
                return plugin;
            }
        }
        return null;
    }

    public boolean install(String name) {
        EditorPlugin plugin = create(name);
        if (plugin == null) {
            return false;
        }
        for (EditorPlugin p : installed) {
            if (p.name().equals(name)) {
                return false;
            }
        }
        installed.add(plugin);
        return true;
    }

    public String[] installed() {
        String[] out = new String[installed.size()];
        for (int i = 0; i < installed.size(); i++) {
            out[i] = installed.get(i).name();
        }
        return out;
    }

    public int pluginCount() {
        return installed.size();
    }

    public String run(String text) {
        String out = text;
        // Polymorphic call: each `p` executes its own transformation in installation order
        for (EditorPlugin p : installed) {
            out = p.execute(out);
        }
        return out;
    }
}

public class PluginEditorDesign {
    public static void main(String[] args) {
        // Test 1: Empty editor returns original text unchanged
        PluginEditor emptyEditor = new PluginEditor();
        assert emptyEditor.pluginCount() == 0 : "New editor should have 0 plugins";
        assert emptyEditor.run(" b ").equals(" b ") : "Empty editor should not alter text";

        // Test 2: Order matters — trim then exclaim on " b " -> "b!"
        PluginEditor trimFirst = new PluginEditor();
        assert trimFirst.install("trim");
        assert trimFirst.install("exclaim");
        assert !trimFirst.install("trim") : "Duplicate install should return false";
        assert !trimFirst.install("unknown") : "Unknown plugin should return false";
        assert trimFirst.pluginCount() == 2;
        assert Arrays.equals(trimFirst.installed(), new String[]{"trim", "exclaim"});
        String res1 = trimFirst.run(" b ");
        System.out.println("trim -> exclaim on \" b \": \"" + res1 + "\"");
        assert res1.equals("b!") : "Expected \"b!\"";

        // Test 3: Reverse order — exclaim then trim on " b " -> "b !"
        PluginEditor exclaimFirst = new PluginEditor();
        assert exclaimFirst.install("exclaim");
        assert exclaimFirst.install("trim");
        String res2 = exclaimFirst.run(" b ");
        System.out.println("exclaim -> trim on \" b \": \"" + res2 + "\"");
        assert res2.equals("b !") : "Expected \"b !\"";

        // Test 4: Full chain — trim -> upper -> exclaim on " hello " -> "HELLO!"
        PluginEditor fullEditor = new PluginEditor();
        fullEditor.install("trim");
        fullEditor.install("upper");
        fullEditor.install("exclaim");
        String res3 = fullEditor.run(" hello ");
        System.out.println("trim -> upper -> exclaim on \" hello \": \"" + res3 + "\"");
        assert res3.equals("HELLO!") : "Expected \"HELLO!\"";

        System.out.println("All PluginEditorDesign tests passed!");
    }
}
