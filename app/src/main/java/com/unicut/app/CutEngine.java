package com.unicut.app;

import java.util.*;

/** Offline rectangular free-layout optimizer. */
public final class CutEngine {
    private CutEngine() {}
    public static final class Part {
        public final String id; public final int w,h,qty; public final boolean rotate;
        public Part(String id,int w,int h,int qty,boolean rotate) {
            if(id==null||id.trim().isEmpty()||w<=0||h<=0||qty<=0) throw new IllegalArgumentException("شناسه، ابعاد و تعداد قطعه باید معتبر و مثبت باشد");
            this.id=id.trim(); this.w=w; this.h=h; this.qty=qty; this.rotate=rotate;
        }
    }
    public static final class Placement {
        public final String id; public final int x,y,w,h; public final boolean rotated;
        Placement(String id,int x,int y,int w,int h,boolean r){this.id=id;this.x=x;this.y=y;this.w=w;this.h=h;rotated=r;}
    }
    public static final class Sheet {
        public final int width,height; public final List<Placement> placements=new ArrayList<>();
        Sheet(int w,int h){width=w;height=h;}
        public long usedArea(){long a=0;for(Placement p:placements)a+=(long)p.w*p.h;return a;}
        public double utilization(){return (double)usedArea()/((long)width*height)*100.0;}
    }
    private static final class R {int x,y,w,h;R(int x,int y,int w,int h){this.x=x;this.y=y;this.w=w;this.h=h;}}

    public static List<Sheet> sheets(int W,int H,int available,int kerf,int margin,List<Part> source,boolean rotate) {
        if(W<=0||H<=0||available<=0||kerf<0||margin<0||2L*margin>=W||2L*margin>=H) throw new IllegalArgumentException("مشخصات ورق، تیغ یا حاشیه نامعتبر است");
        if(source==null||source.isEmpty()) throw new IllegalArgumentException("حداقل یک قطعه وارد کنید");
        List<Part> all=new ArrayList<>();
        for(Part p:source){if(p==null)throw new IllegalArgumentException("قطعه خالی است");for(int i=0;i<p.qty;i++)all.add(p);}
        all.sort((a,b)->Long.compare((long)b.w*b.h,(long)a.w*a.h));
        List<Sheet> result=new ArrayList<>();
        for(Part p:all){boolean done=false;for(Sheet s:result)if(place(s,p,kerf,margin,rotate)){done=true;break;}
            if(!done){if(result.size()>=available)throw new IllegalArgumentException("تعداد ورق کافی نیست؛ ورق موردنیاز بیشتر از "+available+" است");Sheet s=new Sheet(W,H);result.add(s);if(!place(s,p,kerf,margin,rotate))throw new IllegalArgumentException("قطعه "+p.id+" با حاشیه و تیغ در ورق جا نمی‌شود");}}
        validate(result,kerf,margin); return result;
    }
    private static boolean place(Sheet s,Part p,int k,int m,boolean globalRotate){
        List<R> free=new ArrayList<>();free.add(new R(m,m,s.width-2*m,s.height-2*m));
        for(Placement q:s.placements){int ex=Math.max(m,q.x-k),ey=Math.max(m,q.y-k),er=Math.min(s.width-m,q.x+q.w+k),eb=Math.min(s.height-m,q.y+q.h+k);split(free,new R(ex,ey,er-ex,eb-ey));}
        int[][] opts=(globalRotate&&p.rotate&&p.w!=p.h)?new int[][]{{p.w,p.h},{p.h,p.w}}:new int[][]{{p.w,p.h}};
        int bi=-1,bw=0,bh=0,bx=0,by=0;long best=Long.MAX_VALUE;boolean rot=false;
        for(int i=0;i<free.size();i++){R f=free.get(i);for(int j=0;j<opts.length;j++){int w=opts[j][0],h=opts[j][1];if(w<=f.w&&h<=f.h){long dw=f.w-w,dh=f.h-h;long score=Math.min(dw,dh)*100000L+Math.max(dw,dh);if(score<best){best=score;bi=i;bw=w;bh=h;bx=f.x;by=f.y;rot=j==1;}}}}
        if(bi<0)return false;s.placements.add(new Placement(p.id,bx,by,bw,bh,rot));return true;
    }
    private static boolean hit(R a,R b){return a.x<b.x+b.w&&a.x+a.w>b.x&&a.y<b.y+b.h&&a.y+a.h>b.y;}
    private static boolean contains(R a,R b){return b.x>=a.x&&b.y>=a.y&&(long)b.x+b.w<=(long)a.x+a.w&&(long)b.y+b.h<=(long)a.y+a.h;}
    private static void split(List<R> fs,R u){
        List<R> add=new ArrayList<>(),del=new ArrayList<>();
        for(R f:fs)if(hit(f,u)){del.add(f);if(u.x>f.x)add.add(new R(f.x,f.y,u.x-f.x,f.h));if((long)u.x+u.w<(long)f.x+f.w)add.add(new R(u.x+u.w,f.y,f.x+f.w-u.x-u.w,f.h));if(u.y>f.y)add.add(new R(f.x,f.y,f.w,u.y-f.y));if((long)u.y+u.h<(long)f.y+f.h)add.add(new R(f.x,u.y+u.h,f.w,f.y+f.h-u.y-u.h));}
        fs.removeAll(del);for(R r:add)if(r.w>0&&r.h>0)fs.add(r);
        for(int i=0;i<fs.size();i++)for(int j=i+1;j<fs.size();j++){if(contains(fs.get(i),fs.get(j)))fs.remove(j--);else if(contains(fs.get(j),fs.get(i))){fs.remove(i--);break;}}
    }
    public static void validate(List<Sheet> ss,int k,int m){
        if(ss==null)throw new IllegalStateException("فهرست ورق نامعتبر است");
        for(Sheet s:ss){if(s==null||s.width<=0||s.height<=0)throw new IllegalStateException("ابعاد ورق نامعتبر است");
            for(int i=0;i<s.placements.size();i++){Placement a=s.placements.get(i);if(a.w<=0||a.h<=0||a.x<m||a.y<m||(long)a.x+a.w>s.width-m||(long)a.y+a.h>s.height-m)throw new IllegalStateException("قطعه خارج محدوده ورق: "+a.id);
                for(int j=i+1;j<s.placements.size();j++){Placement b=s.placements.get(j);boolean separated=(long)a.x+a.w+k<=b.x||(long)b.x+b.w+k<=a.x||(long)a.y+a.h+k<=b.y||(long)b.y+b.h+k<=a.y;if(!separated)throw new IllegalStateException("فاصله تیغ رعایت نشده یا قطعات هم‌پوشانی دارند: "+a.id+" / "+b.id);}}
        }
    }
    public static final class BarPart {public final String id;public final int length,qty;public BarPart(String id,int l,int q){if(id==null||id.trim().isEmpty()||l<=0||q<=0)throw new IllegalArgumentException("مشخصات قطعه شاخه نامعتبر است");this.id=id.trim();length=l;qty=q;}}
    public static final class Bar {public final int stock;public int used,waste;public final List<String> ids=new ArrayList<>();Bar(int s){stock=s;}}
    public static List<Bar> bars(int stock,int kerf,List<BarPart> src){
        if(stock<=0||kerf<0||src==null||src.isEmpty())throw new IllegalArgumentException("طول شاخه، تیغ یا فهرست قطعات نامعتبر است");
        List<BarPart> ps=new ArrayList<>();for(BarPart p:src){if(p==null)throw new IllegalArgumentException("قطعه شاخه خالی است");for(int i=0;i<p.qty;i++){if(p.length>stock)throw new IllegalArgumentException("قطعه از طول شاخه بیشتر است: "+p.id);ps.add(p);}}ps.sort((a,b)->Integer.compare(b.length,a.length));
        List<Bar> out=new ArrayList<>();for(BarPart p:ps){boolean ok=false;for(Bar b:out){int cuts=b.ids.size();if((long)b.used+p.length+(long)kerf*cuts<=stock){b.used+=p.length;b.ids.add(p.id);ok=true;break;}}if(!ok){Bar b=new Bar(stock);b.used=p.length;b.ids.add(p.id);out.add(b);}}
        for(Bar b:out)b.waste=stock-b.used-kerf*Math.max(0,b.ids.size()-1);return out;
    }
}
