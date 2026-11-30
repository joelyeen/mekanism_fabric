package io.github.joelyeen.mekanismfabric.compat.config;
import java.util.*;
public class TomlTest {
  public static void main(String[] a){
    List<String> in = List.of("# c","[general.sub]","\t#x","\tk = 5 # tail","  big = 99999999999","d = 1.5","e = 1.0E10","b = true","s = \"a#b\\\"q\\\\\"","l = [ \"x\", \"y,z\" ]","empty = []","h = 0x10","[top]","name = \"n\"");
    var m = Toml.read(in);
    m.forEach((k,v)->System.out.println(k+" -> "+v+" ("+v.getClass().getSimpleName()+")"));
    System.out.println(Toml.format("a\"b\\c")+" "+Toml.format(List.of("x","y"))+" "+Toml.format(2.0)+" "+Toml.format(Double.POSITIVE_INFINITY));
    String back = Toml.format("a#b\"q\\");
    System.out.println(Toml.read(List.of("s = "+back)).get(List.of("s")).equals("a#b\"q\\"));
  }
}
