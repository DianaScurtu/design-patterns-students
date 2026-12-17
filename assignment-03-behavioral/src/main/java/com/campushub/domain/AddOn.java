package com.campushub.domain;

public enum AddOn {
    CERTIFICATE("Certificate"), CATERING("Catering"), MATERIALS("Printed materials");

    private final String label;

    AddOn(String label) { this.label = label; }

    public String label() { return label; }
}
