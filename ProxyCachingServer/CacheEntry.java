public class CacheEntry{
    byte[] response;
    long timestamp;
    public CacheEntry(byte[] response){
        this.response=response;
        this.timestamp=System.currentTimeMillis();
    }
    public boolean isExpired(){
        long tenSeconds=10*1000;
        return System.currentTimeMillis()-timestamp>tenSeconds;
    }
}