package com.ai.bo;

import lombok.Data;

@Data
public class CatBO {
    private String name;
    private String age;
    private String sex;

    private AddressBO addressBO;
}
