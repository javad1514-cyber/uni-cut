import com.unicut.app.CutEngine;
import java.util.*;
public class CutEngineSmokeTest {
 static void check(boolean ok,String msg){if(!ok)throw new AssertionError(msg);}
 public static void main(String[] args){
  List<CutEngine.Part> p=Arrays.asList(new CutEngine.Part("A",600,400,4,true),new CutEngine.Part("B",800,300,2,true),new CutEngine.Part("C",450,350,3,true));
  List<CutEngine.Sheet> ss=CutEngine.sheets(4200,2100,10,4,10,p,true);int count=0;
  for(CutEngine.Sheet s:ss){count+=s.placements.size();CutEngine.validate(Collections.singletonList(s),4,10);}
  check(count==9,"all sheet parts must be placed");
  List<CutEngine.Bar> bs=CutEngine.bars(6000,4,Arrays.asList(new CutEngine.BarPart("P",1200,3),new CutEngine.BarPart("Q",900,2)));
  check(!bs.isEmpty()&&bs.get(0).waste>=0,"bar optimizer must return nonnegative waste");
  try{CutEngine.sheets(100,100,1,4,10,Arrays.asList(new CutEngine.Part("BIG",200,200,1,false)),true);throw new AssertionError("oversize part accepted");}catch(IllegalArgumentException expected){}
  Random r=new Random(71);for(int t=0;t<250;t++){List<CutEngine.Part> ps=new ArrayList<>();int expected=0;for(int i=0;i<8;i++){int q=1+r.nextInt(3);ps.add(new CutEngine.Part("T"+i,50+r.nextInt(180),50+r.nextInt(180),q,true));expected+=q;}List<CutEngine.Sheet> out=CutEngine.sheets(1000,800,30,3,5,ps,true);int got=0;for(CutEngine.Sheet s:out){got+=s.placements.size();CutEngine.validate(Collections.singletonList(s),3,5);}check(got==expected,"randomized layout lost parts at "+t);}
  System.out.println("PASS: MaxRects layout, sheet quantity, bounds, kerf, rotation, oversize rejection, bar packing and 250 randomized layouts");
  System.out.println("sheets="+ss.size()+", placements="+count+", bars="+bs.size()+", barWaste="+bs.get(0).waste+" mm");
 }
}
