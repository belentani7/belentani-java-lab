package com.belentani.lab.genesis;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class GkMediaTest {
 @Test void pcm() { assertEquals(86400000L,GkMedia.pcmBytes(48000L*300,2,24)); }
 @Test void texture() { assertEquals(20,GkMedia.textureBytes(2,2,4,true)); }
 @Test void invalid() { assertThrows(IllegalArgumentException.class,()->GkMedia.pcmBytes(1,2,7)); }
 @Test void overflow() { assertThrows(ArithmeticException.class,()->GkMedia.pcmBytes(Long.MAX_VALUE,2,24)); }
}
