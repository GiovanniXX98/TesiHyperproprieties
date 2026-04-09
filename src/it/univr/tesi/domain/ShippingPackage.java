package it.univr.tesi.domain;
public class ShippingPackage {
    public final double weight;
    public final int volume;
    public ShippingPackage(double w, int v) { this.weight = w; this.volume = v; }
    @Override public String toString() { return "Pkg(" + weight + "kg, " + volume + "cm3)"; }
}
