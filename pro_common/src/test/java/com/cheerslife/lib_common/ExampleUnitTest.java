package com.cheerslife.lib_common;

import com.cheerslife.lib_common.download.PathUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Example local unit test, which will execute on the development machine (host).
 *
 * @see <a href="http://d.android.com/tools/testing">Testing documentation</a>
 */
public class ExampleUnitTest {
    private String testPath = "test/test/te.fg";
    @Test
    public void testDirPath() {
        String path = PathUtils.getDirPathFromFilepath(testPath);
        System.out.println(path);
        assertEquals("/test/test", path);
    }

    @Test
    public void testFileName() {
        String fileName = PathUtils.getFileNameFromFilePath(testPath);
        assertEquals("te.fg", fileName);
    }

    @Test
    public void testJoin() {
        String join = PathUtils.join("test", "test", "te.fg");
        System.out.println(join);
        assertEquals(testPath, join);
    }
}