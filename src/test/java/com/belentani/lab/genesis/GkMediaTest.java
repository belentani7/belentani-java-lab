package com.belentani.lab.genesis;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class GkMediaTest {
 @Test void pcm() { assertEquals(86400000L,GkMedia.pcmBytes(48000L*300,2,24)); }
 @Test void texture() { assertEquals(20,GkMedia.textureBytes(2,2,4,true)); }
 @Test void invalid() { assertThrows(IllegalArgumentException.class,()->GkMedia.pcmBytes(1,2,7)); }
 @Test void compressedOddDimensions() { assertEquals(48L,GkMedia.blockTextureBytes(9,5,4,4,8,false)); }
 @Test void compressedMipChain() { assertEquals(112L,GkMedia.blockTextureBytes(8,8,4,4,16,true)); }
 @Test void compressedInvalid() { assertThrows(IllegalArgumentException.class,()->GkMedia.blockTextureBytes(4,4,0,4,16,true)); }
 @Test void compressedOverflow() { assertThrows(ArithmeticException.class,()->GkMedia.blockTextureBytes(Integer.MAX_VALUE,Integer.MAX_VALUE,1,1,16,true)); }
 @Test void overflow() { assertThrows(ArithmeticException.class,()->GkMedia.pcmBytes(Long.MAX_VALUE,2,24)); }
}
