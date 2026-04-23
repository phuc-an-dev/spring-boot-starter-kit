package com.example.authenticationservice.testdata.entity;

import com.example.authenticationservice.region.Region;
import com.example.authenticationservice.subregion.SubRegion;

import java.util.UUID;

public class SubRegionTestBuilder {
    private String id = UUID.randomUUID().toString();
    private String name = "Test SubRegion";
    private Region region;
    private Boolean isDeleted = false;

    public static SubRegionTestBuilder builder() {
        return new SubRegionTestBuilder();
    }

    public SubRegionTestBuilder id(String id) {
        this.id = id;
        return this;
    }

    public SubRegionTestBuilder name(String name) {
        this.name = name;
        return this;
    }

    public SubRegionTestBuilder region(Region region) {
        this.region = region;
        return this;
    }

    public SubRegionTestBuilder isDeleted(Boolean isDeleted) {
        this.isDeleted = isDeleted;
        return this;
    }

    public SubRegion build() {
        return SubRegion.builder()
                .id(id)
                .name(name)
                .region(region)
                .isDeleted(isDeleted)
                .build();
    }
}
