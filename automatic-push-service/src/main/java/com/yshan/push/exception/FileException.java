package com.yshan.push.exception;



/**
 * 自定义异常
 */
public class FileException extends RuntimeException {
	private static final long serialVersionUID = 1L;
	
    private String msg;
    private int code;

//    public BizException(String msg) {
//		super(msg);
//		this.msg = msg;
//	}
	
	public FileException(String msg, Throwable e) {
		super(msg, e);
		this.msg = msg;
	}
	
	public FileException(String msg, int code) {
		super(code+":"+msg);
		this.msg = msg;
		this.code = code;
	}

	public FileException(ErrorCodeFile errorCode) {
		super(errorCode.print());
		this.msg = errorCode.getMsg();
		this.code = errorCode.getCode();
	}

	public FileException(String errorCode) {
//		super(errorCode.print());
//		this.msg = errorCode.getMsg();
//		this.code = errorCode.getCode();
	}
	
	public FileException(String msg, int code, Throwable e) {
		super(msg, e);
		this.msg = msg;
		this.code = code;
	}

	public String getMsg() {
		return msg;
	}

	public void setMsg(String msg) {
		this.msg = msg;
	}

	public int getCode() {
		return code;
	}

	public void setCode(int code) {
		this.code = code;
	}
	
	
}
