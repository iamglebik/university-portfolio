package sixth_lab;

import java.io.Serializable;
import java.util.Objects;

public class SubscriberIndex implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private long filePosition;
    private boolean deleted;

    public SubscriberIndex(long filePosition) {
        this.filePosition = filePosition;
        this.deleted = false;
    }

    public long getFilePosition() { return filePosition; }
    public boolean isDeleted() { return deleted; }
    public void markAsDeleted() { this.deleted = true; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        SubscriberIndex that = (SubscriberIndex) o;
        return filePosition == that.filePosition && deleted == that.deleted;
    }

    @Override
    public int hashCode() {
        return Objects.hash(filePosition, deleted);
    }

    @Override
    public String toString() {
        return String.format("SubscriberIndex{position=%d, deleted=%s}", filePosition, deleted);
    }
}
