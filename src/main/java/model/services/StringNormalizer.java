package model.services;

import java.text.Normalizer;

public class StringNormalizer {
    public static String normalize(String value){
        return Normalizer
                .normalize(value, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase();
    }
}
