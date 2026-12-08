package com.unicut.app;
import android.app.*; import android.content.Intent.*;import android.os.*;import android.graphics.Color;import android.view.*;import android.widget.*;import android.database.Cursor;import android.text.InputType;import java.util.*;
public class MainActivity extends Activity {
 EditText sw,sh,n,kerf,margin,rows; TextView output; UniDb db; String lastResult=""; String pendingCsv=""; static final int REQ_CSV=704; int blue=Color.rgb(26,105,180);
 TextView txt(String s){TextView t=new TextView(this);t.setText(s);t.setTextColor(Color.rgb(22,43,70));t.setTextSize(16);t.setPadding(0,9,0,4);return t;}
 EditText textField(String s){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(s);e.setInputType(InputType.TYPE_CLASS_TEXT);return e;}
 EditText field(String s,String v){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(s);e.setInputType(InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);if(v!=null)e.setText(v);return e;}
 Button btn(String s){Button b=new Button(this);b.setText(s);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(blue));return b;}

 public void onCreate(Bundle b){
  super.onCreate(b);
  db=new UniDb(this);
  sw=field("عرض ورق","4200"); sh=field("ارتفاع ورق","2100"); n=field("حداکثر ورق","10"); kerf=field("ضخامت تیغ","4"); margin=field("حاشیه","10");
  getWindow().setStatusBarColor(Color.rgb(220,220,220));
  getWindow().setNavigationBarColor(Color.rgb(220,220,220));
  getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
  buildExactDesktopLikeUI();
 }
 LinearLayout page, leftColumn, topGrid, stockGrid, rightPanel, globalBar;
 TableLayout partTable, stockTable;
 ArrayList<EditText[]> partCells=new ArrayList<>(), stockCells=new ArrayList<>();
 PreviewView preview;
 int border=Color.rgb(170,170,170), headBlue=Color.rgb(190,218,245), headGreen=Color.rgb(195,235,177), toolbar=Color.rgb(239,239,239), textColor=Color.rgb(30,30,30);
 TextView label(String s,int size){TextView t=new TextView(this);t.setText(s);t.setTextColor(textColor);t.setTextSize(size);t.setGravity(Gravity.CENTER_VERTICAL);t.setPadding(5,3,5,3);return t;}
 android.graphics.drawable.GradientDrawable outline(int color){android.graphics.drawable.GradientDrawable d=new android.graphics.drawable.GradientDrawable();d.setColor(color);d.setStroke(1,border);return d;}
 Button tool(String title,String glyph,Runnable run){
  Button b=new Button(this);b.setText(glyph+"\\n"+title);b.setTextSize(10);b.setAllCaps(false);b.setMinWidth(48);b.setMinimumWidth(48);b.setPadding(3,2,3,2);b.setTextColor(Color.DKGRAY);b.setBackgroundTintList(android.content.res.ColorStateList.valueOf(toolbar));b.setOnClickListener(v->run.run());return b;
 }
 void buildExactDesktopLikeUI(){
  page=new LinearLayout(this);page.setOrientation(LinearLayout.VERTICAL);page.setBackgroundColor(Color.WHITE);
  HorizontalScrollView topToolsScroll=new HorizontalScrollView(this);topToolsScroll.setHorizontalScrollBarEnabled(false);
  globalBar=new LinearLayout(this);globalBar.setOrientation(LinearLayout.HORIZONTAL);globalBar.setGravity(Gravity.CENTER_VERTICAL);globalBar.setBackgroundColor(toolbar);
  globalBar.addView(tool("موجودی","▣",()->showStock()));
  globalBar.addView(tool("اضافه","＋",()->addPartRow()));
  globalBar.addView(tool("حذف","×",()->removePartRow()));
  globalBar.addView(tool("باز کردن","📂",()->importPartsDialog()));
  globalBar.addView(tool("ذخیره","▣",()->saveOrder()));
  globalBar.addView(tool("وارد کردن","▤",()->importPartsDialog()));
  globalBar.addView(tool("چاپ","▧",()->showPrintPreview()));
  globalBar.addView(tool("بیشتر","•••",()->moreActions()));
  globalBar.addView(tool("Start","▶",()->sheet()));
  globalBar.addView(tool("تأیید","✓",()->sheet()));
  globalBar.addView(tool("ذخیره","▣",()->saveOrder()));
  globalBar.addView(tool("نقشه","▦",()->sheet()));
  globalBar.addView(tool("DXF","DXF",()->exportCsv()));
  globalBar.addView(tool("چاپ","▤",()->showPrintPreview()));
  globalBar.addView(tool("جدول","▦",()->showOrders()));
  globalBar.addView(tool("استعلام","⌕",()->showStock()));
  globalBar.addView(tool("تنظیمات","⚙",()->settingsDialog()));
  topToolsScroll.addView(globalBar);page.addView(topToolsScroll,new LinearLayout.LayoutParams(-1,58));

  LinearLayout body=new LinearLayout(this);body.setOrientation(LinearLayout.HORIZONTAL);
  leftColumn=new LinearLayout(this);leftColumn.setOrientation(LinearLayout.VERTICAL);leftColumn.setBackgroundColor(Color.WHITE);
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,-1,1.08f);body.addView(leftColumn,lp);
  rightPanel=new LinearLayout(this);rightPanel.setOrientation(LinearLayout.VERTICAL);rightPanel.setBackgroundColor(Color.rgb(250,250,250));
  body.addView(rightPanel,new LinearLayout.LayoutParams(0,-1,0.92f));
  buildPartsPanel();buildStockPanel();buildRightPanel();
  page.addView(body,new LinearLayout.LayoutParams(-1,0,1));
  setContentView(page);
  syncRowsFromGrid();
 }
 void buildPartsPanel(){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setBackgroundColor(Color.WHITE);
  LinearLayout bar=new LinearLayout(this);bar.setBackgroundColor(toolbar);
  bar.addView(tool("اضافه","＋",()->addPartRow()));bar.addView(tool("حذف","×",()->removePartRow()));
  bar.addView(tool("وارد کردن","▤",()->importPartsDialog()));bar.addView(tool("چاپ","▧",()->showPrintPreview()));
  bar.addView(tool("استیکر","▣",()->showPrintPreview()));bar.addView(tool("ابزار","⚒",()->moreActions()));
  panel.addView(bar,new LinearLayout.LayoutParams(-1,42));
  LinearLayout opts=new LinearLayout(this);opts.setGravity(Gravity.CENTER_VERTICAL);
  CheckBox columns=new CheckBox(this);columns.setText("فهرست مطالب");columns.setChecked(true);opts.addView(columns);
  CheckBox waste=new CheckBox(this);waste.setText("بافت");opts.addView(waste);
  CheckBox remnants=new CheckBox(this);remnants.setText("نوارهای لب");opts.addView(remnants);
  CheckBox stone=new CheckBox(this);stone.setText("سنگ زنی");opts.addView(stone);
  CheckBox customer=new CheckBox(this);customer.setText("نام مشتری");opts.addView(customer);
  panel.addView(opts,new LinearLayout.LayoutParams(-1,32));
  HorizontalScrollView hs=new HorizontalScrollView(this);partTable=new TableLayout(this);partTable.setStretchAllColumns(true);
  addHeader(partTable,new String[]{"انتخاب","#","طول","عرض","تعداد","مواد","چرخش","برچسب"},headBlue);
  for(int i=0;i<4;i++)addPartRow();
  hs.addView(partTable);panel.addView(hs,new LinearLayout.LayoutParams(-1,0,1));
  leftColumn.addView(panel,new LinearLayout.LayoutParams(-1,0,1.08f));
 }
 void buildStockPanel(){
  LinearLayout panel=new LinearLayout(this);panel.setOrientation(LinearLayout.VERTICAL);panel.setBackgroundColor(Color.WHITE);
  LinearLayout bar=new LinearLayout(this);bar.setBackgroundColor(toolbar);
  bar.addView(tool("اضافه","＋",()->stockDialog()));bar.addView(tool("حذف","×",()->deleteSelectedStock()));
  bar.addView(tool("وارد کردن","▤",()->importStockDialog()));bar.addView(tool("چاپ","▧",()->showStock()));
  bar.addView(tool("استیکر","▣",()->showStock()));bar.addView(tool("تاریخ","◷",()->showOrders()));
  bar.addView(tool("مرتب سازی","↕",()->showStock()));bar.addView(tool("ابزار","⚒",()->moreActions()));
  panel.addView(bar,new LinearLayout.LayoutParams(-1,42));
  LinearLayout opts=new LinearLayout(this);opts.setGravity(Gravity.CENTER_VERTICAL);
  CheckBox c1=new CheckBox(this);c1.setText("ستون ها");c1.setChecked(true);opts.addView(c1);
  CheckBox c2=new CheckBox(this);c2.setText("فهرست مطالب");c2.setChecked(true);opts.addView(c2);
  CheckBox c3=new CheckBox(this);c3.setText("اولویت");opts.addView(c3);panel.addView(opts,new LinearLayout.LayoutParams(-1,30));
  HorizontalScrollView hs=new HorizontalScrollView(this);stockTable=new TableLayout(this);stockTable.setStretchAllColumns(true);
  addHeader(stockTable,new String[]{"#","طول","عرض","تعداد","مواد","برچسب","قیمت"},headGreen);
  hs.addView(stockTable);panel.addView(hs,new LinearLayout.LayoutParams(-1,0,1));
  leftColumn.addView(panel,new LinearLayout.LayoutParams(-1,0,0.92f));
 }
 void buildRightPanel(){
  TextView blank=label("",12);blank.setBackgroundColor(toolbar);rightPanel.addView(blank,new LinearLayout.LayoutParams(-1,1));
  preview=new PreviewView();rightPanel.addView(preview,new LinearLayout.LayoutParams(-1,0,1));
  TextView status=label("UNI CUT  |  آماده",12);status.setPadding(8,5,8,5);status.setBackgroundColor(toolbar);rightPanel.addView(status);
 }
 void addHeader(TableLayout table,String[] titles,int color){
  TableRow r=new TableRow(this);
  for(String s:titles){TextView t=label(s,12);t.setBackground(outline(color));r.addView(t,new TableRow.LayoutParams(100,38));}
  table.addView(r);
 }
 EditText cell(String value,int type){
  EditText e=new EditText(this);e.setSingleLine(true);e.setText(value);e.setTextSize(12);e.setPadding(5,1,5,1);e.setTextColor(Color.BLACK);
  e.setInputType(type==0?InputType.TYPE_CLASS_TEXT:InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
  e.setBackground(outline(Color.WHITE));return e;
 }
 void addPartRow(){
  if(partTable==null)return;
  int n=partCells.size()+1;TableRow r=new TableRow(this);
  CheckBox selected=new CheckBox(this);selected.setChecked(true);r.addView(selected,new TableRow.LayoutParams(40,30));
  EditText id=cell("P"+n,0),w=cell("600",1),h=cell("400",1),q=cell("1",1),mat=cell("MDF",0);
  CheckBox rot=new CheckBox(this);rot.setChecked(true);r.addView(id);r.addView(w);r.addView(h);r.addView(q);r.addView(mat);r.addView(rot);
  EditText tag=cell("",0);r.addView(tag);partTable.addView(r);partCells.add(new EditText[]{id,w,h,q,mat,tag});
  syncRowsFromGrid();
 }
 void removePartRow(){if(partCells.isEmpty())return;partTable.removeViewAt(partTable.getChildCount()-1);partCells.remove(partCells.size()-1);syncRowsFromGrid();}
 void syncRowsFromGrid(){
  if(rows==null)rows=new EditText(this);StringBuilder b=new StringBuilder();
  for(EditText[] a:partCells){if(b.length()>0)b.append("\\n");b.append(a[0].getText()).append(",").append(a[1].getText()).append(",").append(a[2].getText()).append(",").append(a[3].getText()).append(",1");}
  rows.setText(b.toString());
 }
 void refreshPreview(){if(preview!=null)preview.invalidate();}
 class PreviewView extends View{
  android.graphics.Paint p=new android.graphics.Paint(3);
  PreviewView(){super(MainActivity.this);setBackgroundColor(Color.rgb(250,250,250));}
  protected void onDraw(android.graphics.Canvas c){super.onDraw(c);p.setColor(Color.rgb(80,80,80));p.setTextSize(16);c.drawText("نقشه برش و پیش‌نمایش",18,26,p);
   if(lastResult.isEmpty()){p.setTextSize(13);c.drawText("برای مشاهده نقشه، محاسبه را اجرا کنید.",18,52,p);return;}
   p.setTextSize(12);String[] lines=lastResult.split("\\n");float y=54;for(int i=0;i<Math.min(lines.length,Math.max(1,(getHeight()-60)/19));i++){c.drawText(lines[i],12,y,p);y+=19;}
  }
 }
 void importPartsDialog(){
  EditText e=new EditText(this);e.setMinLines(5);e.setText("A,600,400,4,1\\nB,800,300,2,1");
  new AlertDialog.Builder(this).setTitle("ورود قطعات (نام،طول،عرض،تعداد،چرخش)").setView(e).setPositiveButton("ورود",(d,w)->{partTable.removeViews(1,partTable.getChildCount()-1);partCells.clear();for(String line:e.getText().toString().split("\\n")){String[] a=line.split(",");if(a.length>=4){addPartRow();EditText[] r=partCells.get(partCells.size()-1);r[0].setText(a[0]);r[1].setText(a[1]);r[2].setText(a[2]);r[3].setText(a[3]);if(a.length>4)r[5].setText(a[4]);}}syncRowsFromGrid();}).setNegativeButton("لغو",null).show();
 }
 void importStockDialog(){stockDialog();}
 void moreActions(){
  String[] a={"محاسبه برش ورق","محاسبه شاخه ۶ متری","ذخیره سفارش","ثبت ورق در انبار","مشاهده انبار","مشاهده سفارش‌ها","مصرف موجودی و ثبت باقیمانده","ویرایش موجودی","پشتیبان CSV"};
  new AlertDialog.Builder(this).setTitle("ابزارهای UNI CUT").setItems(a,(d,w)->{switch(w){case 0:sheet();break;case 1:bar();break;case 2:saveOrder();break;case 3:stockDialog();break;case 4:showStock();break;case 5:showOrders();break;case 6:consumeDialog();break;case 7:editStockDialog();break;case 8:exportCsv();break;}}).show();
 }
 void showPrintPreview(){new AlertDialog.Builder(this).setTitle("پیش‌نمایش خروجی").setMessage(lastResult.isEmpty()?"ابتدا محاسبه را اجرا کنید":lastResult).setPositiveButton("بستن",null).show();}
 void settingsDialog(){
  LinearLayout box=new LinearLayout(this);box.setPadding(18,0,18,0);box.setOrientation(1);
  EditText a=field("عرض ورق",sw.getText().toString()),b=field("ارتفاع ورق",sh.getText().toString()),c=field("حداکثر تعداد ورق",n.getText().toString()),d=field("ضخامت تیغ",kerf.getText().toString()),e=field("حاشیه",margin.getText().toString());
  box.addView(a);box.addView(b);box.addView(c);box.addView(d);box.addView(e);
  new AlertDialog.Builder(this).setTitle("تنظیمات برش (میلی‌متر)").setView(box).setPositiveButton("ذخیره",(x,w)->{sw.setText(a.getText());sh.setText(b.getText());n.setText(c.getText());kerf.setText(d.getText());margin.setText(e.getText());}).setNegativeButton("لغو",null).show();
 }
 void deleteSelectedStock(){showStock();}
 int val(EditText e){return Integer.parseInt(e.getText().toString().trim());}
 void sheet(){try{syncRowsFromGrid();List<CutEngine.Part> ps=new ArrayList<>();for(String line:rows.getText().toString().split("\n")){if(line.trim().isEmpty())continue;String[] a=line.trim().split(",");if(a.length<5)throw new IllegalArgumentException("فرمت هر سطر: نام,عرض,ارتفاع,تعداد,چرخش(1 یا 0)");ps.add(new CutEngine.Part(a[0].trim(),Integer.parseInt(a[1].trim()),Integer.parseInt(a[2].trim()),Integer.parseInt(a[3].trim()),a[4].trim().equals("1")));}List<CutEngine.Sheet> ss=CutEngine.sheets(val(sw),val(sh),val(n),val(kerf),val(margin),ps,true);StringBuilder z=new StringBuilder("روش: چیدمان آزاد MaxRects\nورق مصرفی: "+ss.size()+"\n");for(int i=0;i<ss.size();i++){z.append("\nورق ").append(i+1).append(" | راندمان ").append(String.format(Locale.US,"%.1f",ss.get(i).utilization())).append("%\n");for(CutEngine.Placement pp:ss.get(i).placements)z.append(pp.id).append(" | X ").append(pp.x).append(" Y ").append(pp.y).append(" | ").append(pp.w).append("×").append(pp.h).append(pp.rotated?" | چرخیده":"").append("\n");}lastResult=z.toString();output.setText(lastResult);refreshPreview();}catch(Exception e){output.setText("خطا: "+e.getMessage());}}
 void bar(){try{List<CutEngine.BarPart> ps=new ArrayList<>();for(String line:rows.getText().toString().split("\n")){if(line.trim().isEmpty())continue;String[] a=line.trim().split(",");if(a.length>=4)ps.add(new CutEngine.BarPart(a[0].trim(),Integer.parseInt(a[2].trim()),Integer.parseInt(a[3].trim())));}List<CutEngine.Bar> bs=CutEngine.bars(6000,val(kerf),ps);StringBuilder z=new StringBuilder("شاخه مصرفی: "+bs.size()+"\n");for(int i=0;i<bs.size();i++)z.append("شاخه ").append(i+1).append(" | قطعات ").append(bs.get(i).ids).append(" | باقیمانده ").append(bs.get(i).waste).append(" mm\n");lastResult=z.toString();output.setText(lastResult);refreshPreview();}catch(Exception e){output.setText("خطا: "+e.getMessage());}}
 void saveOrder(){if(lastResult.isEmpty()){toast("ابتدا محاسبه انجام دهید");return;}EditText title=new EditText(this);title.setHint("نام سفارش یا مشتری");new AlertDialog.Builder(this).setTitle("ذخیره سفارش").setView(title).setPositiveButton("ذخیره",(d,w)->{try{db.saveOrder(title.getText().toString().trim().isEmpty()?"سفارش بدون نام":title.getText().toString().trim(),"MDF",val(sw),val(sh),val(n),val(kerf),val(margin),rows.getText().toString(),lastResult);toast("سفارش ذخیره شد");}catch(Exception e){toast(e.getMessage());}}).setNegativeButton("انصراف",null).show();}
 void stockDialog(){
  LinearLayout box=new LinearLayout(this);box.setPadding(18,0,18,0);box.setOrientation(1);
  EditText mat=textField("جنس (MDF/نئوپان/شیشه/سنگ)");mat.setText("MDF");
  EditText label=textField("کد ورق");
  EditText w=field("عرض","2800");EditText h=field("ارتفاع","2070");
  EditText q=field("تعداد","1");EditText price=field("قیمت هر ورق","0");
  box.addView(mat);box.addView(label);box.addView(w);box.addView(h);box.addView(q);box.addView(price);
  CheckBox rem=new CheckBox(this);rem.setText("باقیمانده ورق");box.addView(rem);
  new AlertDialog.Builder(this).setTitle("ثبت موجودی").setView(box).setPositiveButton("ثبت",(d,x)->{
   try{db.addStock(mat.getText().toString(),label.getText().toString(),val(w),val(h),val(q),Double.parseDouble(price.getText().toString()),rem.isChecked());toast("موجودی ثبت شد");}
   catch(Exception e){toast("اطلاعات نامعتبر: "+e.getMessage());}
  }).setNegativeButton("لغو",null).show();
 }
 void showStock(){Cursor c=db.stock();StringBuilder s=new StringBuilder();ArrayList<Long> ids=new ArrayList<>();while(c.moveToNext()){ids.add(c.getLong(0));s.append("#").append(c.getLong(0)).append(" | ").append(c.getString(1)).append(" | ").append(c.getString(2)).append(" | ").append(c.getInt(3)).append("×").append(c.getInt(4)).append(" | تعداد ").append(c.getInt(5)).append(" | قیمت ").append(c.getDouble(6)).append(c.getInt(7)==1?" | باقیمانده":" | اصلی").append("\n");}c.close();if(s.length()==0)s.append("انبار خالی است");new AlertDialog.Builder(this).setTitle("انبار").setMessage(s.toString()).setPositiveButton("بستن",null).setNeutralButton("حذف اولین مورد",(d,w)->{if(ids.size()>0){db.deleteStock(ids.get(0));showStock();}}).show();}

 void consumeDialog(){
  Cursor c=db.stock();ArrayList<Long> ids=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();
  while(c.moveToNext()){ids.add(c.getLong(0));labels.add("#"+c.getLong(0)+" "+c.getString(1)+" "+c.getInt(3)+"×"+c.getInt(4)+" موجودی:"+c.getInt(5));}c.close();
  if(ids.isEmpty()){toast("انبار خالی است");return;}
  Spinner pick=new Spinner(this);pick.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
  LinearLayout box=new LinearLayout(this);box.setPadding(18,0,18,0);box.setOrientation(1);box.addView(pick);
  EditText used=field("تعداد مصرف","1"),rw=field("عرض باقیمانده (۰=ندارد)","0"),rh=field("ارتفاع باقیمانده (۰=ندارد)","0");box.addView(used);box.addView(rw);box.addView(rh);
  new AlertDialog.Builder(this).setTitle("مصرف موجودی و ثبت باقیمانده").setView(box).setPositiveButton("تأیید مصرف",(d,w)->{try{long id=ids.get(pick.getSelectedItemPosition());int q=val(used),a=val(rw),b=val(rh);double cost=db.estimateStockCost(id,q);db.consumeStock(id,q,a,b);toast("مصرف ثبت شد. هزینه برآوردی مواد: "+cost);}catch(Exception e){toast("خطا: "+e.getMessage());}}).setNegativeButton("انصراف",null).show();
 }
 void editStockDialog(){
  Cursor c=db.stock();ArrayList<Long> ids=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();ArrayList<String[]> data=new ArrayList<>();
  while(c.moveToNext()){ids.add(c.getLong(0));labels.add("#"+c.getLong(0)+" "+c.getString(1)+" "+c.getInt(3)+"×"+c.getInt(4));data.add(new String[]{c.getString(1),c.getString(2),""+c.getInt(3),""+c.getInt(4),""+c.getInt(5),""+c.getDouble(6),""+c.getInt(7)});}c.close();
  if(ids.isEmpty()){toast("انبار خالی است");return;}Spinner pick=new Spinner(this);pick.setAdapter(new ArrayAdapter<>(this,android.R.layout.simple_spinner_dropdown_item,labels));
  LinearLayout box=new LinearLayout(this);box.setPadding(18,0,18,0);box.setOrientation(1);box.addView(pick);
  EditText mat=textField("جنس"),label=textField("کد"),w=field("عرض",""),h=field("ارتفاع",""),q=field("تعداد",""),price=field("قیمت","");CheckBox rem=new CheckBox(this);rem.setText("باقیمانده");
  box.addView(mat);box.addView(label);box.addView(w);box.addView(h);box.addView(q);box.addView(price);box.addView(rem);
  pick.setOnItemSelectedListener(new android.widget.AdapterView.OnItemSelectedListener(){public void onNothingSelected(android.widget.AdapterView<?> p){} public void onItemSelected(android.widget.AdapterView<?> p,View v,int pos,long id){String[] a=data.get(pos);mat.setText(a[0]);label.setText(a[1]);w.setText(a[2]);h.setText(a[3]);q.setText(a[4]);price.setText(a[5]);rem.setChecked(a[6].equals("1"));}});
  new AlertDialog.Builder(this).setTitle("ویرایش موجودی").setView(box).setPositiveButton("ذخیره",(d,x)->{try{db.updateStock(ids.get(pick.getSelectedItemPosition()),mat.getText().toString(),label.getText().toString(),val(w),val(h),val(q),Double.parseDouble(price.getText().toString()),rem.isChecked());toast("موجودی ویرایش شد");}catch(Exception e){toast("خطا: "+e.getMessage());}}).setNegativeButton("لغو",null).show();
 }
 void exportCsv(){
  StringBuilder out=new StringBuilder("\\uFEFFUNI BACKUP CSV\n[STOCK]\nID,Material,Label,Width,Height,Quantity,UnitPrice,IsRemnant\n");
  Cursor c=db.allStockForExport();while(c.moveToNext()){for(int i=0;i<8;i++){if(i>0)out.append(',');out.append(csv(c.getString(i)));}out.append('\n');}c.close();
  out.append("[ORDERS]\nID,Title,Material,SheetW,SheetH,SheetCount,Kerf,Margin,Parts,Result,CreatedAt\n");
  c=db.allOrdersForExport();while(c.moveToNext()){for(int i=0;i<11;i++){if(i>0)out.append(',');out.append(csv(c.getString(i)));}out.append('\n');}c.close();
  pendingCsv=out.toString();Intent create=new Intent(Intent.ACTION_CREATE_DOCUMENT);create.addCategory(Intent.CATEGORY_OPENABLE);create.setType("text/csv");create.putExtra(Intent.EXTRA_TITLE,"UNI_Backup.csv");startActivityForResult(create,REQ_CSV);
 }
 String csv(String s){if(s==null)return "";return "\""+s.replace("\"","\"\"")+"\"";}
 void showOrders(){Cursor c=db.orders();StringBuilder s=new StringBuilder();ArrayList<Long> ids=new ArrayList<>();while(c.moveToNext()){ids.add(c.getLong(0));s.append("#").append(c.getLong(0)).append(" | ").append(c.getString(1)).append(" | ").append(c.getString(2)).append(" | ورق: ").append(c.getInt(3)).append("\n");}c.close();if(ids.size()==0)s.append("سفارشی ذخیره نشده");new AlertDialog.Builder(this).setTitle("سفارش‌ها").setMessage(s.toString()).setPositiveButton("بستن",null).setNeutralButton("نمایش اولین سفارش",(d,w)->{if(ids.size()>0)detail(ids.get(0));}).show();}
 void detail(long id){Cursor c=db.order(id);if(c.moveToFirst()){String s="عنوان: "+c.getString(0)+"\nجنس: "+c.getString(1)+"\nابعاد: "+c.getInt(2)+"×"+c.getInt(3)+"\nقطعات:\n"+c.getString(7)+"\nنتیجه:\n"+c.getString(8);new AlertDialog.Builder(this).setTitle("جزئیات سفارش").setMessage(s).setPositiveButton("بستن",null).show();}c.close();}
 protected void onActivityResult(int requestCode,int resultCode,Intent data){super.onActivityResult(requestCode,resultCode,data);if(requestCode==REQ_CSV&&resultCode==RESULT_OK&&data!=null&&data.getData()!=null){try{java.io.OutputStream os=getContentResolver().openOutputStream(data.getData());os.write(pendingCsv.getBytes("UTF-8"));os.close();toast("فایل پشتیبان CSV ذخیره شد");}catch(Exception e){toast("خطا در ذخیره فایل: "+e.getMessage());}}}
 void toast(String s){Toast.makeText(this,s,Toast.LENGTH_LONG).show();}
 protected void onDestroy(){if(db!=null)db.close();super.onDestroy();}
}
