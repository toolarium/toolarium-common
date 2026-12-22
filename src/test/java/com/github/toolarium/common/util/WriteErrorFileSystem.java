/*
 * WriteErrorFileSystem.java
 *
 * Copyright by toolarium, all rights reserved.
 */
package com.github.toolarium.common.util;

import java.io.FilterOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.net.URI;
import java.nio.channels.ClosedByInterruptException;
import java.nio.channels.SeekableByteChannel;
import java.nio.file.AccessMode;
import java.nio.file.CopyOption;
import java.nio.file.DirectoryStream;
import java.nio.file.FileStore;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.PathMatcher;
import java.nio.file.WatchService;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.FileAttribute;
import java.nio.file.attribute.FileAttributeView;
import java.nio.file.attribute.UserPrincipalLookupService;
import java.nio.file.spi.FileSystemProvider;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;


/**
 * A file system which simulates a write error: it delegates to the default file system, but the first write into the file
 * with the given name fails after a few bytes, e.g. as on a full disk. Optionally the second write is interrupted. All
 * further writes work.
 *
 * @author patrick
 */
final class WriteErrorFileSystem extends FileSystem {
    /** The message of the simulated write error. */
    static final String ERROR_MESSAGE = "simulated write error";

    private static final FileSystemProvider PROVIDER = FileSystems.getDefault().provider();
    private final FileSystemProvider provider = new WriteErrorProvider();
    private final AtomicInteger writes = new AtomicInteger();
    private final String failingFileName;
    private final boolean interruptSecondWrite;


    /**
     * Constructor for WriteErrorFileSystem
     *
     * @param failingFileName the name of the file whose first write fails
     * @param interruptSecondWrite true to interrupt the thread during the second write into this file
     */
    WriteErrorFileSystem(String failingFileName, boolean interruptSecondWrite) {
        this.failingFileName = failingFileName;
        this.interruptSecondWrite = interruptSecondWrite;
    }


    /**
     * Gets how many times the file with the given name was opened to write.
     *
     * @return the number of writes
     */
    int getWrites() {
        return writes.get();
    }


    /**
     * Wraps a path of the default file system into a path of this file system.
     *
     * @param path the path of the default file system
     * @return the path of this file system
     */
    Path wrap(Path path) {
        return (Path) Proxy.newProxyInstance(getClass().getClassLoader(), new Class<?>[] {Path.class}, new PathHandler(path));
    }


    /**
     * Gets the path of the default file system.
     *
     * @param path the path
     * @return the path of the default file system
     */
    private static Path unwrap(Path path) {
        if (path != null && Proxy.isProxyClass(path.getClass())) {
            return ((PathHandler) Proxy.getInvocationHandler(path)).delegate;
        }

        return path;
    }


    /**
     * @see java.nio.file.FileSystem#provider()
     */
    @Override
    public FileSystemProvider provider() {
        return provider;
    }


    /**
     * @see java.nio.file.FileSystem#close()
     */
    @Override
    public void close() {
        throw new UnsupportedOperationException();
    }


    /**
     * @see java.nio.file.FileSystem#isOpen()
     */
    @Override
    public boolean isOpen() {
        return true;
    }


    /**
     * @see java.nio.file.FileSystem#isReadOnly()
     */
    @Override
    public boolean isReadOnly() {
        return false;
    }


    /**
     * @see java.nio.file.FileSystem#getSeparator()
     */
    @Override
    public String getSeparator() {
        return FileSystems.getDefault().getSeparator();
    }


    /**
     * @see java.nio.file.FileSystem#getRootDirectories()
     */
    @Override
    public Iterable<Path> getRootDirectories() {
        throw new UnsupportedOperationException();
    }


    /**
     * @see java.nio.file.FileSystem#getFileStores()
     */
    @Override
    public Iterable<FileStore> getFileStores() {
        throw new UnsupportedOperationException();
    }


    /**
     * @see java.nio.file.FileSystem#supportedFileAttributeViews()
     */
    @Override
    public Set<String> supportedFileAttributeViews() {
        return FileSystems.getDefault().supportedFileAttributeViews();
    }


    /**
     * @see java.nio.file.FileSystem#getPath(java.lang.String, java.lang.String[])
     */
    @Override
    public Path getPath(String first, String... more) {
        return wrap(FileSystems.getDefault().getPath(first, more));
    }


    /**
     * @see java.nio.file.FileSystem#getPathMatcher(java.lang.String)
     */
    @Override
    public PathMatcher getPathMatcher(String syntaxAndPattern) {
        throw new UnsupportedOperationException();
    }


    /**
     * @see java.nio.file.FileSystem#getUserPrincipalLookupService()
     */
    @Override
    public UserPrincipalLookupService getUserPrincipalLookupService() {
        throw new UnsupportedOperationException();
    }


    /**
     * @see java.nio.file.FileSystem#newWatchService()
     */
    @Override
    public WatchService newWatchService() {
        throw new UnsupportedOperationException();
    }


    /**
     * Delegates the methods of a path, all returned paths belong to this file system.
     */
    private final class PathHandler implements InvocationHandler {
        private final Path delegate;


        /**
         * Constructor for PathHandler
         *
         * @param delegate the path of the default file system
         */
        PathHandler(Path delegate) {
            this.delegate = delegate;
        }


        /**
         * @see java.lang.reflect.InvocationHandler#invoke(java.lang.Object, java.lang.reflect.Method, java.lang.Object[])
         */
        @Override
        public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
            if ("getFileSystem".equals(method.getName())) {
                return WriteErrorFileSystem.this;
            }

            Object[] arguments = null;
            if (args != null) {
                arguments = args.clone();
                for (int i = 0; i < arguments.length; i++) {
                    if (arguments[i] instanceof Path) {
                        arguments[i] = unwrap((Path) arguments[i]);
                    }
                }
            }

            try {
                final Object result = method.invoke(delegate, arguments);
                if (result instanceof Path) {
                    return wrap((Path) result);
                }

                return result;
            } catch (InvocationTargetException e) {
                throw e.getCause();
            }
        }
    }


    /**
     * Writes some bytes and fails.
     */
    private static final class FailingOutputStream extends FilterOutputStream {
        private final boolean interrupt;


        /**
         * Constructor for FailingOutputStream
         *
         * @param out the output stream
         * @param interrupt true to interrupt the thread, false for a write error
         */
        FailingOutputStream(OutputStream out, boolean interrupt) {
            super(out);
            this.interrupt = interrupt;
        }


        /**
         * @see java.io.FilterOutputStream#write(byte[], int, int)
         */
        @Override
        public void write(byte[] b, int off, int len) throws IOException {
            out.write(b, off, Math.min(len, 2));
            if (interrupt) {
                // the same behavior as an interruptible channel
                Thread.currentThread().interrupt();
                throw new ClosedByInterruptException();
            }

            throw new IOException(ERROR_MESSAGE);
        }
    }


    /**
     * A directory stream of a list.
     */
    private static final class ListDirectoryStream implements DirectoryStream<Path> {
        private final List<Path> entries;


        /**
         * Constructor for ListDirectoryStream
         *
         * @param entries the entries
         */
        ListDirectoryStream(List<Path> entries) {
            this.entries = entries;
        }


        /**
         * @see java.nio.file.DirectoryStream#iterator()
         */
        @Override
        public Iterator<Path> iterator() {
            return entries.iterator();
        }


        /**
         * @see java.io.Closeable#close()
         */
        @Override
        public void close() {
            // nothing to close
        }
    }


    /**
     * The provider which delegates to the default file system.
     */
    private final class WriteErrorProvider extends FileSystemProvider {

        /**
         * @see java.nio.file.spi.FileSystemProvider#getScheme()
         */
        @Override
        public String getScheme() {
            return "write-error";
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#newFileSystem(java.net.URI, java.util.Map)
         */
        @Override
        public FileSystem newFileSystem(URI uri, Map<String, ?> env) {
            throw new UnsupportedOperationException();
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#getFileSystem(java.net.URI)
         */
        @Override
        public FileSystem getFileSystem(URI uri) {
            throw new UnsupportedOperationException();
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#getPath(java.net.URI)
         */
        @Override
        public Path getPath(URI uri) {
            throw new UnsupportedOperationException();
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#newByteChannel(java.nio.file.Path, java.util.Set, java.nio.file.attribute.FileAttribute[])
         */
        @Override
        public SeekableByteChannel newByteChannel(Path path, Set<? extends OpenOption> options, FileAttribute<?>... attrs) throws IOException {
            return PROVIDER.newByteChannel(unwrap(path), options, attrs);
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#newInputStream(java.nio.file.Path, java.nio.file.OpenOption[])
         */
        @Override
        public InputStream newInputStream(Path path, OpenOption... options) throws IOException {
            return PROVIDER.newInputStream(unwrap(path), options);
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#newOutputStream(java.nio.file.Path, java.nio.file.OpenOption[])
         */
        @Override
        public OutputStream newOutputStream(Path path, OpenOption... options) throws IOException {
            final OutputStream outputStream = PROVIDER.newOutputStream(unwrap(path), options);
            if (!path.getFileName().toString().equals(failingFileName)) {
                return outputStream;
            }

            final int write = writes.incrementAndGet();
            if (write == 1 || (write == 2 && interruptSecondWrite)) {
                return new FailingOutputStream(outputStream, write == 2);
            }

            return outputStream;
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#newDirectoryStream(java.nio.file.Path, java.nio.file.DirectoryStream.Filter)
         */
        @Override
        public DirectoryStream<Path> newDirectoryStream(Path dir, DirectoryStream.Filter<? super Path> filter) throws IOException {
            final List<Path> entries = new ArrayList<Path>();
            try (DirectoryStream<Path> stream = PROVIDER.newDirectoryStream(unwrap(dir), entry -> true)) {
                stream.forEach(entry -> entries.add(wrap(entry)));
            }

            return new ListDirectoryStream(entries);
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#createDirectory(java.nio.file.Path, java.nio.file.attribute.FileAttribute[])
         */
        @Override
        public void createDirectory(Path dir, FileAttribute<?>... attrs) {
            throw new UnsupportedOperationException();
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#delete(java.nio.file.Path)
         */
        @Override
        public void delete(Path path) {
            throw new UnsupportedOperationException();
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#copy(java.nio.file.Path, java.nio.file.Path, java.nio.file.CopyOption[])
         */
        @Override
        public void copy(Path source, Path target, CopyOption... options) {
            throw new UnsupportedOperationException();
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#move(java.nio.file.Path, java.nio.file.Path, java.nio.file.CopyOption[])
         */
        @Override
        public void move(Path source, Path target, CopyOption... options) {
            throw new UnsupportedOperationException();
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#isSameFile(java.nio.file.Path, java.nio.file.Path)
         */
        @Override
        public boolean isSameFile(Path path, Path path2) throws IOException {
            return PROVIDER.isSameFile(unwrap(path), unwrap(path2));
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#isHidden(java.nio.file.Path)
         */
        @Override
        public boolean isHidden(Path path) throws IOException {
            return PROVIDER.isHidden(unwrap(path));
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#getFileStore(java.nio.file.Path)
         */
        @Override
        public FileStore getFileStore(Path path) throws IOException {
            return PROVIDER.getFileStore(unwrap(path));
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#checkAccess(java.nio.file.Path, java.nio.file.AccessMode[])
         */
        @Override
        public void checkAccess(Path path, AccessMode... modes) throws IOException {
            PROVIDER.checkAccess(unwrap(path), modes);
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#getFileAttributeView(java.nio.file.Path, java.lang.Class, java.nio.file.LinkOption[])
         */
        @Override
        public <V extends FileAttributeView> V getFileAttributeView(Path path, Class<V> type, LinkOption... options) {
            return PROVIDER.getFileAttributeView(unwrap(path), type, options);
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#readAttributes(java.nio.file.Path, java.lang.Class, java.nio.file.LinkOption[])
         */
        @Override
        public <A extends BasicFileAttributes> A readAttributes(Path path, Class<A> type, LinkOption... options) throws IOException {
            return PROVIDER.readAttributes(unwrap(path), type, options);
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#readAttributes(java.nio.file.Path, java.lang.String, java.nio.file.LinkOption[])
         */
        @Override
        public Map<String, Object> readAttributes(Path path, String attributes, LinkOption... options) throws IOException {
            return PROVIDER.readAttributes(unwrap(path), attributes, options);
        }


        /**
         * @see java.nio.file.spi.FileSystemProvider#setAttribute(java.nio.file.Path, java.lang.String, java.lang.Object, java.nio.file.LinkOption[])
         */
        @Override
        public void setAttribute(Path path, String attribute, Object value, LinkOption... options) {
            throw new UnsupportedOperationException();
        }
    }
}
