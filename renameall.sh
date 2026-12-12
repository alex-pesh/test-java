cd /home/alexander/workspace/project/test-java && find src/main/java -name "*Sample.java" -type f | while read -r file; do
  newfile="${file/Sample.java/Demo.java}"
  classname=$(basename "$file" .java)
  newclassname="${classname/Sample/Demo}"
  git mv "$file" "$newfile"
  sed -i "s/\b${classname}\b/${newclassname}/g" "$newfile"
  echo "Renamed: $file -> $newfile ($classname -> $newclassname)"
done