package com.edtech.edtechplatform.service;

import com.edtech.edtechplatform.dtos.CategoryPageResponseDto;
import com.edtech.edtechplatform.dtos.CategoryRequestDto;
import com.edtech.edtechplatform.entities.Category;
import com.edtech.edtechplatform.entities.Course;
import com.edtech.edtechplatform.entities.User;
import com.edtech.edtechplatform.repository.CategoryRepository;
import com.edtech.edtechplatform.repository.CourseRepository;
import org.bson.types.ObjectId;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit Tests for CategoryService
 *
 * Tests category management operations
 */
@ExtendWith(MockitoExtension.class)
class CategoryServiceTest {

    @Mock
    private CategoryRepository categoryRepository;

    @Mock
    private CourseRepository courseRepository;

    @InjectMocks
    private CategoryService categoryService;

    private CategoryRequestDto categoryRequestDto;
    private Category testCategory;
    private Course testCourse;

    @BeforeEach
    void setUp() {
        categoryRequestDto = new CategoryRequestDto();
        categoryRequestDto.setName("Programming");
        categoryRequestDto.setDescription("Programming courses");
        categoryRequestDto.setCourseIds(new ArrayList<>());

        testCategory = new Category();
        testCategory.setId(new ObjectId());
        testCategory.setName("Programming");
        testCategory.setDescription("Programming courses");
        testCategory.setCourses(new ArrayList<>());

        testCourse = new Course();
        testCourse.setId(new ObjectId());
        testCourse.setCourseName("Java Basics");
        testCourse.setStatus("Published");
        testCourse.setStudentsEnrolled(new ArrayList<>());
    }

    @Test
    @DisplayName("Should create category without courses successfully")
    void testCreateCategory_WithoutCourses() {
        // Arrange
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        // Act
        categoryService.createCategory(categoryRequestDto);

        // Assert
        ArgumentCaptor<Category> categoryCaptor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository, times(1)).save(categoryCaptor.capture());

        Category capturedCategory = categoryCaptor.getValue();
        assertEquals("Programming", capturedCategory.getName());
        assertEquals("Programming courses", capturedCategory.getDescription());
        assertTrue(capturedCategory.getCourses().isEmpty());
    }

    @Test
    @DisplayName("Should create category with courses successfully")
    void testCreateCategory_WithCourses() {
        // Arrange
        ObjectId courseId = new ObjectId();
        categoryRequestDto.setCourseIds(List.of(courseId.toHexString()));

        when(courseRepository.findById(courseId)).thenReturn(Optional.of(testCourse));
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        // Act
        categoryService.createCategory(categoryRequestDto);

        // Assert
        verify(courseRepository, times(1)).findById(courseId);
        ArgumentCaptor<Category> categoryCaptor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository, times(1)).save(categoryCaptor.capture());

        Category capturedCategory = categoryCaptor.getValue();
        assertEquals(1, capturedCategory.getCourses().size());
    }

    @Test
    @DisplayName("Should throw NoSuchElementException when course not found during category creation")
    void testCreateCategory_CourseNotFound() {
        // Arrange
        ObjectId courseId = new ObjectId();
        categoryRequestDto.setCourseIds(List.of(courseId.toHexString()));

        when(courseRepository.findById(courseId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            categoryService.createCategory(categoryRequestDto);
        });

        verify(courseRepository, times(1)).findById(courseId);
        verify(categoryRepository, never()).save(any(Category.class));
    }

    @Test
    @DisplayName("Should get all categories successfully")
    void testGetAllCategories_Success() {
        // Arrange
        List<Category> categories = Arrays.asList(testCategory, new Category());
        when(categoryRepository.findAll()).thenReturn(categories);

        // Act
        List<Category> result = categoryService.getAllCategories();

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        verify(categoryRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should return empty list when no categories exist")
    void testGetAllCategories_Empty() {
        // Arrange
        when(categoryRepository.findAll()).thenReturn(new ArrayList<>());

        // Act
        List<Category> result = categoryService.getAllCategories();

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(categoryRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should get category page details successfully")
    void testGetCategoryPageDetails_Success() {
        // Arrange
        ObjectId categoryId = new ObjectId();
        testCategory.setId(categoryId);
        testCategory.setCourses(List.of(testCourse));

        Category otherCategory = new Category();
        otherCategory.setId(new ObjectId());
        otherCategory.setName("Data Science");

        Course topCourse = new Course();
        topCourse.setId(new ObjectId());
        topCourse.setCourseName("Python for Data Science");
        topCourse.setStatus("Published");
        topCourse.setStudentsEnrolled(Arrays.asList(new User(), new User(), new User()));

        Category categoryWithTopCourse = new Category();
        categoryWithTopCourse.setCourses(List.of(topCourse));

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.findByIdNot(categoryId)).thenReturn(List.of(otherCategory));
        when(categoryRepository.findAll()).thenReturn(Arrays.asList(testCategory, categoryWithTopCourse));

        // Act
        CategoryPageResponseDto result = categoryService.getCategoryPageDetails(categoryId.toHexString());

        // Assert
        assertNotNull(result);
        assertNotNull(result.getSelectedCategory());
        assertEquals(testCategory.getId(), result.getSelectedCategory().getId());
        assertNotNull(result.getDifferentCategory());
        assertNotNull(result.getMostSellingCourses());

        verify(categoryRepository, times(1)).findById(categoryId);
        verify(categoryRepository, times(1)).findByIdNot(categoryId);
        verify(categoryRepository, times(1)).findAll();
    }

    @Test
    @DisplayName("Should throw NoSuchElementException when category not found")
    void testGetCategoryPageDetails_CategoryNotFound() {
        // Arrange
        ObjectId categoryId = new ObjectId();
        when(categoryRepository.findById(categoryId)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            categoryService.getCategoryPageDetails(categoryId.toHexString());
        });

        verify(categoryRepository, times(1)).findById(categoryId);
    }

    @Test
    @DisplayName("Should throw NoSuchElementException when no published courses in category")
    void testGetCategoryPageDetails_NoPublishedCourses() {
        // Arrange
        ObjectId categoryId = new ObjectId();
        Course draftCourse = new Course();
        draftCourse.setStatus("Draft");
        testCategory.setCourses(List.of(draftCourse));

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));

        // Act & Assert
        assertThrows(NoSuchElementException.class, () -> {
            categoryService.getCategoryPageDetails(categoryId.toHexString());
        });
    }

    @Test
    @DisplayName("Should handle empty list of other categories")
    void testGetCategoryPageDetails_NoOtherCategories() {
        // Arrange
        ObjectId categoryId = new ObjectId();
        testCategory.setId(categoryId);
        testCategory.setCourses(List.of(testCourse));

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.findByIdNot(categoryId)).thenReturn(new ArrayList<>());
        when(categoryRepository.findAll()).thenReturn(List.of(testCategory));

        // Act
        CategoryPageResponseDto result = categoryService.getCategoryPageDetails(categoryId.toHexString());

        // Assert
        assertNotNull(result);
        assertNull(result.getDifferentCategory());
    }

    @Test
    @DisplayName("Should sort most selling courses by enrollment count")
    void testGetCategoryPageDetails_MostSellingCoursesSorted() {
        // Arrange
        ObjectId categoryId = new ObjectId();
        testCategory.setId(categoryId);

        Course course1 = new Course();
        course1.setCourseName("Course 1");
        course1.setStatus("Published");
        course1.setStudentsEnrolled(Arrays.asList(new User(), new User()));

        Course course2 = new Course();
        course2.setCourseName("Course 2");
        course2.setStatus("Published");
        course2.setStudentsEnrolled(Arrays.asList(new User(), new User(), new User(), new User()));

        testCategory.setCourses(List.of(course1));

        Category anotherCategory = new Category();
        anotherCategory.setCourses(List.of(course2));

        when(categoryRepository.findById(categoryId)).thenReturn(Optional.of(testCategory));
        when(categoryRepository.findByIdNot(categoryId)).thenReturn(List.of(anotherCategory));
        when(categoryRepository.findAll()).thenReturn(Arrays.asList(testCategory, anotherCategory));

        // Act
        CategoryPageResponseDto result = categoryService.getCategoryPageDetails(categoryId.toHexString());

        // Assert
        assertNotNull(result);
        List<Course> mostSellingCourses = result.getMostSellingCourses();
        assertFalse(mostSellingCourses.isEmpty());
        // First course should have more students
        if (mostSellingCourses.size() > 1) {
            assertTrue(mostSellingCourses.get(0).getStudentsEnrolled().size() >=
                       mostSellingCourses.get(1).getStudentsEnrolled().size());
        }
    }

    @Test
    @DisplayName("Should create category with multiple courses")
    void testCreateCategory_MultipleCourses() {
        // Arrange
        ObjectId courseId1 = new ObjectId();
        ObjectId courseId2 = new ObjectId();
        categoryRequestDto.setCourseIds(Arrays.asList(courseId1.toHexString(), courseId2.toHexString()));

        Course course2 = new Course();
        course2.setId(courseId2);
        course2.setCourseName("Python Basics");

        when(courseRepository.findById(courseId1)).thenReturn(Optional.of(testCourse));
        when(courseRepository.findById(courseId2)).thenReturn(Optional.of(course2));
        when(categoryRepository.save(any(Category.class))).thenReturn(testCategory);

        // Act
        categoryService.createCategory(categoryRequestDto);

        // Assert
        verify(courseRepository, times(1)).findById(courseId1);
        verify(courseRepository, times(1)).findById(courseId2);
        ArgumentCaptor<Category> categoryCaptor = ArgumentCaptor.forClass(Category.class);
        verify(categoryRepository, times(1)).save(categoryCaptor.capture());

        Category capturedCategory = categoryCaptor.getValue();
        assertEquals(2, capturedCategory.getCourses().size());
    }
}

