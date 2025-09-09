package com.k9lil.core.worldgen.structure;

public class StructureLayer {
    private String structureId;
    private final int rotation;

    public StructureLayer(String structureId, int rotation) {
        this.structureId = structureId;
        this.rotation = rotation;
    }

    public String getStructureId() {
        return structureId;
    }

    public int getRotation() {
        return rotation;
    }

    public void setEmpty(){ structureId = StructurePool.getEmptyStructure(); }
}

