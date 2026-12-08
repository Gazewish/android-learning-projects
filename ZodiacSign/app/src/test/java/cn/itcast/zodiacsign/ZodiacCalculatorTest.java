package cn.itcast.zodiacsign;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ZodiacCalculatorTest {

    @Test
    public void testSampleCaseFromLab() {
        assertEquals("摩羯座", ZodiacCalculator.getZodiacSign(1, 12));
    }

    @Test
    public void testAllTwelveBoundaries() {
        assertEquals("摩羯座", ZodiacCalculator.getZodiacSign(1, 19));
        assertEquals("水瓶座", ZodiacCalculator.getZodiacSign(1, 20));
        assertEquals("水瓶座", ZodiacCalculator.getZodiacSign(2, 18));
        assertEquals("双鱼座", ZodiacCalculator.getZodiacSign(2, 19));
        assertEquals("双鱼座", ZodiacCalculator.getZodiacSign(2, 29));
        assertEquals("双鱼座", ZodiacCalculator.getZodiacSign(3, 20));
        assertEquals("白羊座", ZodiacCalculator.getZodiacSign(3, 21));
        assertEquals("白羊座", ZodiacCalculator.getZodiacSign(4, 19));
        assertEquals("金牛座", ZodiacCalculator.getZodiacSign(4, 20));
        assertEquals("金牛座", ZodiacCalculator.getZodiacSign(5, 20));
        assertEquals("双子座", ZodiacCalculator.getZodiacSign(5, 21));
        assertEquals("双子座", ZodiacCalculator.getZodiacSign(6, 21));
        assertEquals("巨蟹座", ZodiacCalculator.getZodiacSign(6, 22));
        assertEquals("巨蟹座", ZodiacCalculator.getZodiacSign(7, 22));
        assertEquals("狮子座", ZodiacCalculator.getZodiacSign(7, 23));
        assertEquals("狮子座", ZodiacCalculator.getZodiacSign(8, 22));
        assertEquals("处女座", ZodiacCalculator.getZodiacSign(8, 23));
        assertEquals("处女座", ZodiacCalculator.getZodiacSign(9, 22));
        assertEquals("天秤座", ZodiacCalculator.getZodiacSign(9, 23));
        assertEquals("天秤座", ZodiacCalculator.getZodiacSign(10, 23));
        assertEquals("天蝎座", ZodiacCalculator.getZodiacSign(10, 24));
        assertEquals("天蝎座", ZodiacCalculator.getZodiacSign(11, 22));
        assertEquals("射手座", ZodiacCalculator.getZodiacSign(11, 23));
        assertEquals("射手座", ZodiacCalculator.getZodiacSign(12, 21));
        assertEquals("摩羯座", ZodiacCalculator.getZodiacSign(12, 22));
    }

    @Test
    public void testDateValidation() {
        assertTrue(ZodiacCalculator.isValidDate(2, 29));
        assertFalse(ZodiacCalculator.isValidDate(2, 30));
        assertFalse(ZodiacCalculator.isValidDate(4, 31));
        assertFalse(ZodiacCalculator.isValidDate(0, 10));
        assertFalse(ZodiacCalculator.isValidDate(13, 1));
        assertFalse(ZodiacCalculator.isValidDate(5, 0));
    }
}
