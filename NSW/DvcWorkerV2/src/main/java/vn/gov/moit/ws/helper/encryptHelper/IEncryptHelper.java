package vn.gov.moit.ws.helper.encryptHelper;

public interface IEncryptHelper {
    String encrypt(String key, String value);
    String decrypt(String key, String encrypted);
}
