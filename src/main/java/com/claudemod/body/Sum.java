package com.claudemod.body;

import java.util.List;
import java.util.function.Predicate;

/** A sum or a question he writes himself: numbers and names, + - * / %, < > <= >= == !=, and or not, a ? b : c, and functions. Yes is 1, no is 0. */
interface Sum {
    /** What a name says right now, and what a function makes of its numbers. */
    interface Names { double of(String name); double of(String f, double[] in); }
    double at(Names n);

    /** names: which ones there are; a function is asked for by its name and how many it takes, "max/2". Throws IllegalArgumentException, in words for him. */
    static Sum read(String s, Predicate<String> names) { Reader r = new Reader(s, names); Sum all = r.pick(); r.end(); return all; }
    /** Several of them with commas between. */
    static List<Sum> row(String s, Predicate<String> names) { Reader r = new Reader(s, names); List<Sum> all = new java.util.ArrayList<>(List.of(r.pick())); while (r.on(",")) all.add(r.pick()); r.end(); return all; }

    final class Reader {
        private final String s; private final Predicate<String> names; private int at, deep;
        Reader(String s, Predicate<String> names) { this.s = s; this.names = names; }
        private void skip() { while (at < s.length() && Character.isWhitespace(s.charAt(at))) at++; }
        private boolean on(String w) { skip(); if (!s.startsWith(w, at) || Character.isLetter(w.charAt(0)) && at + w.length() < s.length() && Character.isJavaIdentifierPart(s.charAt(at + w.length()))) return false; at += w.length(); return true; }
        private IllegalArgumentException wrong(String what) { return new IllegalArgumentException(what + ", at \"" + s.substring(Math.min(at, s.length())) + "\" of \"" + s + "\""); }
        void end() { skip(); if (at < s.length()) throw wrong("I can't read on"); }
        Sum pick() { if (++deep > 60) throw wrong("too deep"); Sum if0 = or(); if (on("?")) { Sum a = pick(); if (!on(":")) throw wrong("a : is missing"); Sum b = pick(); Sum q = if0; if0 = n -> q.at(n) != 0 ? a.at(n) : b.at(n); } deep--; return if0; }
        private Sum or() { Sum a = and(); while (on("||") || on("or")) { Sum l = a, r = and(); a = n -> l.at(n) != 0 || r.at(n) != 0 ? 1 : 0; } return a; }
        private Sum and() { Sum a = not(); while (on("&&") || on("and")) { Sum l = a, r = not(); a = n -> l.at(n) != 0 && r.at(n) != 0 ? 1 : 0; } return a; }
        private Sum not() { if (on("not")) { Sum a = not(); return n -> a.at(n) != 0 ? 0 : 1; } return than(); }
        private Sum than() {
            Sum a = plus(); for (String w : new String[] {"<=", ">=", "==", "!=", "<", ">"}) if (on(w)) { Sum b = plus(); return n -> { double x = a.at(n), y = b.at(n); return switch (w) { case "<=" -> x <= y; case ">=" -> x >= y; case "==" -> Math.abs(x - y) < 1e-6; case "!=" -> Math.abs(x - y) >= 1e-6; case "<" -> x < y; default -> x > y; } ? 1 : 0; }; } return a;
        }
        private Sum plus() { Sum a = times(); while (true) { Sum l = a; if (on("+")) { Sum r = times(); a = n -> l.at(n) + r.at(n); } else if (on("-")) { Sum r = times(); a = n -> l.at(n) - r.at(n); } else return a; } }
        private Sum times() { Sum a = one(); while (true) { Sum l = a; if (on("*")) { Sum r = one(); a = n -> l.at(n) * r.at(n); } else if (on("/")) { Sum r = one(); a = n -> { double by = r.at(n); return by == 0 ? 0 : l.at(n) / by; }; } else if (on("%")) { Sum r = one(); a = n -> { double by = r.at(n); return by == 0 ? 0 : l.at(n) % by; }; } else return a; } }
        private Sum one() {
            if (++deep > 60) throw wrong("too deep"); try { if (on("-")) { Sum a = one(); return n -> -a.at(n); } if (!s.startsWith("!=", at) && on("!")) { Sum a = one(); return n -> a.at(n) != 0 ? 0 : 1; } if (on("(")) { Sum a = pick(); if (!on(")")) throw wrong("a ) is missing"); return a; }
                skip(); int from = at; while (at < s.length() && (Character.isLetterOrDigit(s.charAt(at)) || s.charAt(at) == '_' || s.charAt(at) == '.' || s.charAt(at) == ':' && s.startsWith("pack.", from) && at + 1 < s.length() && Character.isLetter(s.charAt(at + 1)))) at++; String w = s.substring(from, at); if (w.isEmpty()) throw wrong("a number or a name is missing");
                if (Character.isDigit(w.charAt(0)) || w.charAt(0) == '.') { try { double v = Double.parseDouble(w); return n -> v; } catch (NumberFormatException e) { at = from; throw wrong("that's no number"); } }
                if (on("(")) { List<Sum> in = new java.util.ArrayList<>(); if (!on(")")) { do in.add(pick()); while (on(",")); if (!on(")")) throw wrong("a ) is missing"); } if (!names.test(w + "/" + in.size())) { at = from; throw wrong("there's no " + w + " of " + in.size()); } return n -> n.of(w, in.stream().mapToDouble(x -> x.at(n)).toArray()); }
                if (w.equals("true") || w.equals("false")) { double v = w.equals("true") ? 1 : 0; return n -> v; } if (!names.test(w)) { at = from; throw wrong("there's no " + w); } return n -> n.of(w);
            } finally { deep--; }
        }
    }
}
