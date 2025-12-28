package memory;

public class SharedMatrix {

    private volatile SharedVector[] vectors = {}; // underlying vectors

    public SharedMatrix() {
        // TODO: initialize empty matrix
    }

    public SharedMatrix(double[][] matrix) {
        // TODO: construct matrix as row-major SharedVectors
    }

    public void loadRowMajor(double[][] matrix) {
        // TODO: replace internal data with new row-major matrix
    }

    public void loadColumnMajor(double[][] matrix) {
        // TODO: replace internal data with new column-major matrix
    }

    public double[][] readRowMajor() {
        // TODO: return matrix contents as a row-major double[][]
        return null;
    }

    public SharedVector get(int index) {
        acquireAllVectorReadLocks(vectors);
        try{
            return vectors[index];
        }
        finally {
            releaseAllVectorReadLocks(vectors);
        }
        // TODO: return vector at index
    }

    public int length() {
        acquireAllVectorReadLocks(vectors);
        try{
            return vectors.length;
        }
        finally {
            releaseAllVectorReadLocks(vectors);
        }
        // TODO: return number of stored vectors
    }

    public VectorOrientation getOrientation() {
        acquireAllVectorReadLocks(vectors);
        try{
            return vectors[0].getOrientation();
        }
        finally {
            releaseAllVectorReadLocks(vectors);
        }
        // TODO: return orientation
    }

    private void acquireAllVectorReadLocks(SharedVector[] vecs) {
        for (SharedVector v : vecs) {
            v.readLock();
        }
        // TODO: acquire read lock for each vector
    }

    private void releaseAllVectorReadLocks(SharedVector[] vecs) {
        for(int i = vecs.length - 1; i >= 0; i--) {
            vecs[i].readUnlock();
        }
        // TODO: release read locks
    }

    private void acquireAllVectorWriteLocks(SharedVector[] vecs) {
        for (SharedVector v : vecs) {
            v.writeLock();
        }
        // TODO: acquire write lock for each vector
    }

    private void releaseAllVectorWriteLocks(SharedVector[] vecs) {
        for(int i = vecs.length - 1; i >= 0; i--) {
            vecs[i].writeUnlock();
        }
        // TODO: release write locks
    }
}
