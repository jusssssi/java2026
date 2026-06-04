package com.example.demo_lab2_2.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PaginationHelperTest {

    @Test
    void testPageInfoMiddlePage() {
        var pageInfo = PaginationHelper.createPageInfo(2, 10, 10, 95);

        assertEquals(2, pageInfo.getCurrentPage());
        assertEquals(10, pageInfo.getTotalPages());
        assertEquals(10, pageInfo.getPageSize());
        assertEquals(95, pageInfo.getTotalItems());
        assertTrue(pageInfo.hasPrevious());
        assertTrue(pageInfo.hasNext());
        assertEquals(1, pageInfo.getPreviousPage());
        assertEquals(3, pageInfo.getNextPage());
    }

    @Test
    void testPageInfoFirstPage() {
        var pageInfo = PaginationHelper.createPageInfo(1, 10, 10, 95);

        assertFalse(pageInfo.hasPrevious());
        assertTrue(pageInfo.hasNext());
        assertEquals(1, pageInfo.getPreviousPage());
        assertEquals(2, pageInfo.getNextPage());
    }

    @Test
    void testPageInfoLastPage() {
        var pageInfo = PaginationHelper.createPageInfo(10, 10, 10, 95);

        assertTrue(pageInfo.hasPrevious());
        assertFalse(pageInfo.hasNext());
        assertEquals(9, pageInfo.getPreviousPage());
        assertEquals(10, pageInfo.getNextPage());
    }

    @Test
    void testPageInfoSinglePage() {
        var pageInfo = PaginationHelper.createPageInfo(1, 1, 10, 5);

        assertFalse(pageInfo.hasPrevious());
        assertFalse(pageInfo.hasNext());
        assertEquals(1, pageInfo.getPreviousPage());
        assertEquals(1, pageInfo.getNextPage());
    }

    @Test
    void testGetValidPage() {
        assertEquals(1, PaginationHelper.getValidPage(0, 10));
        assertEquals(1, PaginationHelper.getValidPage(-5, 10));
        assertEquals(10, PaginationHelper.getValidPage(15, 10));
        assertEquals(5, PaginationHelper.getValidPage(5, 10));
    }
}