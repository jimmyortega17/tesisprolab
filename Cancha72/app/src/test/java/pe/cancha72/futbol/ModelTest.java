package pe.cancha72.futbol;
import org.junit.Test;
import static org.junit.Assert.*;
import static pe.cancha72.futbol.Model.*;
public class ModelTest {
 @Test public void example(){assertArrayEquals(new int[]{53,24,23,1,1},forecast(new Form(8,14,8),new Form(8,10,12),false));}
 @Test public void minimum(){assertNull(forecast(new Form(2,1,2),new Form(8,2,3),false));}
 @Test public void lastEight(){Form f=new Form(0,0,0);for(int i=0;i<12;i++)f.add(1,2);assertEquals(8,f.n);assertEquals(16,f.conceded);}
 @Test public void probabilities(){
  for(int i=0;i<=160;i++){
   int[] r=forecast(new Form(8,i,12),new Form(8,10,8),false);
   assertEquals(100,r[0]+r[1]+r[2]);assertTrue(r[0]>=0&&r[1]>=0&&r[2]>=0);
  }
 }
}
