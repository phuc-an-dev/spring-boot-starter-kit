package com.example.authenticationservice.global.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum TimezoneId {

    // Asia
    ASIA_HO_CHI_MINH("Asia/Ho_Chi_Minh"),
    ASIA_BANGKOK("Asia/Bangkok"),
    ASIA_SINGAPORE("Asia/Singapore"),
    ASIA_KUALA_LUMPUR("Asia/Kuala_Lumpur"),
    ASIA_JAKARTA("Asia/Jakarta"),
    ASIA_MANILA("Asia/Manila"),
    ASIA_TOKYO("Asia/Tokyo"),
    ASIA_SEOUL("Asia/Seoul"),
    ASIA_SHANGHAI("Asia/Shanghai"),
    ASIA_HONG_KONG("Asia/Hong_Kong"),
    ASIA_TAIPEI("Asia/Taipei"),
    ASIA_KOLKATA("Asia/Kolkata"),
    ASIA_DHAKA("Asia/Dhaka"),
    ASIA_KARACHI("Asia/Karachi"),
    ASIA_DUBAI("Asia/Dubai"),
    ASIA_RIYADH("Asia/Riyadh"),
    ASIA_JERUSALEM("Asia/Jerusalem"),

    // Europe
    EUROPE_LONDON("Europe/London"),
    EUROPE_PARIS("Europe/Paris"),
    EUROPE_BERLIN("Europe/Berlin"),
    EUROPE_ROME("Europe/Rome"),
    EUROPE_MADRID("Europe/Madrid"),
    EUROPE_AMSTERDAM("Europe/Amsterdam"),
    EUROPE_STOCKHOLM("Europe/Stockholm"),
    EUROPE_MOSCOW("Europe/Moscow"),
    EUROPE_ISTANBUL("Europe/Istanbul"),

    // Americas
    AMERICA_NEW_YORK("America/New_York"),
    AMERICA_CHICAGO("America/Chicago"),
    AMERICA_DENVER("America/Denver"),
    AMERICA_LOS_ANGELES("America/Los_Angeles"),
    AMERICA_ANCHORAGE("America/Anchorage"),
    AMERICA_SAO_PAULO("America/Sao_Paulo"),
    AMERICA_MEXICO_CITY("America/Mexico_City"),
    AMERICA_TORONTO("America/Toronto"),
    AMERICA_VANCOUVER("America/Vancouver"),
    AMERICA_BOGOTA("America/Bogota"),
    AMERICA_LIMA("America/Lima"),
    AMERICA_BUENOS_AIRES("America/Argentina/Buenos_Aires"),

    // Pacific & Oceania
    PACIFIC_HONOLULU("Pacific/Honolulu"),
    PACIFIC_AUCKLAND("Pacific/Auckland"),
    PACIFIC_FIJI("Pacific/Fiji"),
    AUSTRALIA_SYDNEY("Australia/Sydney"),
    AUSTRALIA_MELBOURNE("Australia/Melbourne"),
    AUSTRALIA_PERTH("Australia/Perth"),

    // Africa
    AFRICA_CAIRO("Africa/Cairo"),
    AFRICA_JOHANNESBURG("Africa/Johannesburg"),
    AFRICA_NAIROBI("Africa/Nairobi"),
    AFRICA_LAGOS("Africa/Lagos"),

    // UTC
    UTC("UTC");

    private final String ianaId;

    @Override
    public String toString() {
        return ianaId;
    }
}
