package cc.local.screentimeout;
final class Duration {
 static int parse(String h,String m){
  int hours=h.isEmpty()?0:Integer.parseInt(h),mins=m.isEmpty()?0:Integer.parseInt(m);
  long total=hours*60L+mins;
  if(hours<0||mins<0||total<1||total>Integer.MAX_VALUE/60000) throw new IllegalArgumentException();
  return (int)(total*60000);
 }
 static String label(int ms){
  if(ms<0)return "读取失败";
  int h=ms/3600000,m=ms/60000%60,s=ms/1000%60;
  return ((h>0?h+" 小时 ":"")+(m>0?m+" 分钟 ":"")+(s>0||ms<60000?s+" 秒":"")).trim();
 }
}
