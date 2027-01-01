package cc.local.screentimeout;
class Test { public static void main(String[] args){
for(int n:new int[]{10,30,60,300,600,1200,1440,6000,35760,35791})assert Duration.parse(""+(n/60),""+(n%60))==n*60000;
for(String h:new String[]{"999","-1","","2147483647","999999999999"})try{Duration.parse(h,"");throw new AssertionError();}catch(IllegalArgumentException expected){}
try{Duration.parse("596","32");throw new AssertionError();}catch(IllegalArgumentException expected){}
System.out.println(Duration.label(Duration.parse("596","31")));}}
