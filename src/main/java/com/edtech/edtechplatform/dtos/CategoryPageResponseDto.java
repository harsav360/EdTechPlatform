package com.edtech.edtechplatform.dtos;

import com.edtech.edtechplatform.entities.Category;
import com.edtech.edtechplatform.entities.Course;
import lombok.Data;

import java.util.List;

@Data
public class CategoryPageResponseDto {

    Category selectedCategory;
    Category differentCategory;
    List<Course> mostSellingCourses;
}
