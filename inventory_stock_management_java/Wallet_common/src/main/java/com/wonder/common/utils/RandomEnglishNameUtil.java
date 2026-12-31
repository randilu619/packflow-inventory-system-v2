package com.wonder.common.utils;

import java.util.List;
import java.util.Random;

import com.wonder.common.common.SourceEn;

public class RandomEnglishNameUtil {

	public static String getName() {
		
		SourceEn namesEn=new SourceEn();
		List<String> list=namesEn.getNames();
		
		return list.get(new Random().nextInt(list.size()));
	}
}
