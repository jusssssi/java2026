package com.example.demo_lab2_2.util;

public class PaginationHelper {

    public static class PageInfo {
        private final int currentPage;
        private final int totalPages;
        private final int pageSize;
        private final long totalItems;

        public PageInfo(int currentPage, int totalPages, int pageSize, long totalItems) {
            this.currentPage = currentPage;
            this.totalPages = totalPages;
            this.pageSize = pageSize;
            this.totalItems = totalItems;
        }

        public int getCurrentPage() { return currentPage; }
        public int getTotalPages() { return totalPages; }
        public int getPageSize() { return pageSize; }
        public long getTotalItems() { return totalItems; }
        public boolean hasPrevious() { return currentPage > 1; }
        public boolean hasNext() { return currentPage < totalPages; }
        public int getPreviousPage() { return hasPrevious() ? currentPage - 1 : 1; }
        public int getNextPage() { return hasNext() ? currentPage + 1 : totalPages; }

        public int[] getPageNumbers(int maxDisplay) {
            int start = Math.max(1, currentPage - maxDisplay / 2);
            int end = Math.min(totalPages, start + maxDisplay - 1);
            if (end - start + 1 < maxDisplay && start > 1) {
                start = Math.max(1, end - maxDisplay + 1);
            }
            int[] pages = new int[end - start + 1];
            for (int i = 0; i < pages.length; i++) {
                pages[i] = start + i;
            }
            return pages;
        }
    }

    public static PageInfo createPageInfo(int currentPage, int totalPages, int pageSize, long totalItems) {
        return new PageInfo(currentPage, totalPages, pageSize, totalItems);
    }

    public static int getValidPage(int page, int totalPages) {
        if (page < 1) return 1;
        if (page > totalPages && totalPages > 0) return totalPages;
        return page;
    }
}