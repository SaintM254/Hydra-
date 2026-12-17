package com.hydraplus.app;

/** Approximate wellness factors; beverage hydration varies by person and serving. */
final class HydrationMath {
    static final String[] DRINKS={"Water","Tea","Coffee","Milk","Sports Drink","Juice"};
    static final int[] PERCENT={100,95,80,110,105,90};
    static int index(String name){for(int i=0;i<DRINKS.length;i++)if(DRINKS[i].equals(name))return i;return 0;}
    static int effective(int amount,String name){return Math.round(amount*PERCENT[index(name)]/100f);}
    static int climateForWeather(double temperature,double humidity){
        if(temperature>=30)return humidity>=65?1:2;
        if(temperature>=25)return 1;
        if(temperature<=10)return 3;
        return 0;
    }
    private HydrationMath(){}
}
