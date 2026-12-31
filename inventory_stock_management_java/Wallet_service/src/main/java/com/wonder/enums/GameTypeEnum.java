package com.wonder.enums;

public enum GameTypeEnum {

        GUESS_POINT(1, "猜猜點"),
        GUESS_UP_AND_DOWN(2, "猜上猜下");

        private int code;
        private String msg;

        GameTypeEnum(int code, String msg) {
            this.code = code;
            this.msg = msg;
        }

        public static GameTypeEnum getByCode(int code) {
            for (GameTypeEnum gameType : values()) {
                if (gameType.code == code) {
                    return gameType;
                }
            }
            return null;
        }

        public int getCode() {
            return code;
        }

        public String getMsg() {
            return msg;
        }
    }


